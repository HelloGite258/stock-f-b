package com.game.brazil.take;

import com.YLZ.game.constants.BaseConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.brazil.take.dto.*;
import com.game.brazil.channel.dto.QueryDwDetailInfoOutDto;
import com.game.brazil.take.mapper.ElectricityMapper;
import com.game.brazil.take.mapper.TakeOrderMapper;
import com.game.brazil.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.entity.chargring.ChargringWebConfig;
import org.jeecg.modules.system.entity.chargring.ElectricityPilePlayer;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.chargring.ChargringWebConfigMapper;
import org.jeecg.modules.system.mapper.chargring.ElectricityPilePlayerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class TakeOrderServiceImpl implements TakeOrderService {

    @Resource
    private TakeOrderMapper takeOrderMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;

    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;

    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;

    @Resource
    private ElectricityMapper electricityMapper;

    @Resource
    private ElectricityPilePlayerMapper electricityPilePlayerMapper;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private ChargringWebConfigMapper chargringWebConfigMapper;


    @Override
    public IPage<OrderHistoryOutDto> orderHistory(TakeOrderInDto takeOrderInDto) {
        IPage<OrderHistoryOutDto> page = new Page<>(takeOrderInDto.getPage(), 10);
        IPage<OrderHistoryOutDto> list = takeOrderMapper.selectPage(page, ThreadLocalUserData.getUser().getPlayerId(), BaseConstants.DW_COMMON_WITHDRAW, takeOrderInDto.getStatus());
        if (list.getRecords() != null && !list.getRecords().isEmpty()) {
            list.getRecords().forEach(orderHistoryOutDto -> {
                String targetSourceBankAccountNum = orderHistoryOutDto.getCard();
                if (StringUtils.isNotEmpty(targetSourceBankAccountNum)) {
                    String imagePattern = "^https?://.*\\.(?i)(jpg|jpeg|png|gif|bmp|webp)$";
                    boolean isImage = targetSourceBankAccountNum.matches(imagePattern);
                    if (isImage) {
                        orderHistoryOutDto.setIsImage(true);
                        orderHistoryOutDto.setCard(targetSourceBankAccountNum);
                    } else {
                        orderHistoryOutDto.setIsImage(false);
                        orderHistoryOutDto.setCard(targetSourceBankAccountNum.substring(0, 4) + "****" + targetSourceBankAccountNum.substring(0, 4));
                    }
                }
            });
        }
        return page;
    }

    @Override
    public OrderOutDto orderUSDTHistory(TakeOrderInDto takeOrderInDto) {
        OrderOutDto orderOutDto = new OrderOutDto();
        List<BrazilVirtualExchangeLogInfo> list = brazilVirtualExchangeLogInfoMapper.selectList(new LambdaQueryWrapper<BrazilVirtualExchangeLogInfo>()
                .eq(BrazilVirtualExchangeLogInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilVirtualExchangeLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                .orderByDesc(BrazilVirtualExchangeLogInfo::getOperateTime));
        if (list != null && !list.isEmpty()) {
            BigDecimal runningWaterMultiples = BigDecimal.ONE;
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            list.forEach(brazilTranscationLogInfo -> {
                OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
                if (brazilTranscationLogInfo.getOperateTime() != null) {
                    orderHistoryOutDto.setCreateTime(dateFormat.format(brazilTranscationLogInfo.getOperateTime()));
                }
                BigDecimal operateAmount = brazilTranscationLogInfo.getOperateAmount().multiply(runningWaterMultiples);
                orderHistoryOutDto.setAddOrder(brazilTranscationLogInfo.getTransactionId());
                orderHistoryOutDto.setTakeOrder(brazilTranscationLogInfo.getThirdTransactionId());
                orderHistoryOutDto.setMoney(operateAmount);
                orderHistoryOutDto.setCard(brazilTranscationLogInfo.getTargetSourceAddress().substring(0, 4) + "****");
                orderHistoryOutDto.setStatus(brazilTranscationLogInfo.getOperateStatus());
                orderHistoryOutDto.setTrueMoney(brazilTranscationLogInfo.getOperateRealAmount().multiply(runningWaterMultiples));
                orderOutDto.getList().add(orderHistoryOutDto);
            });
        }
        return orderOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void takeOrder(TakeWithdrawalOrderInDto takeWithdrawalOrderInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        if (player == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        // 校验安全密码
        String url = "account=" + playerInfo.getAccountId() + "&password=" + takeWithdrawalOrderInDto.getTake_password() + "&salt" + playerInfo.getSalt();
        String securityPassword = MD5Util.MD5Encode(url, "utf8");
        if (StringUtils.isNotEmpty(takeWithdrawalOrderInDto.getTake_password())) {
            if (StringUtils.isEmpty(playerInfo.getSecurityPassword())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1070);
            }
            if (!securityPassword.equals(playerInfo.getSecurityPassword())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1071);
            }
        }
        // 判断是否存在下分订单
        QueryDwDetailInfoOutDto processingOrder = this.queryProcessingOrder();
        if (processingOrder != null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1116);
        }

        // 金额格式化处理
        takeWithdrawalOrderInDto.setTake_money(takeWithdrawalOrderInDto.getTake_money().setScale(2, RoundingMode.DOWN));
        // 提现金额校验
        if (takeWithdrawalOrderInDto.getTake_money().compareTo(BigDecimal.ZERO) < 1) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1049);
        }
        //提现最低金额和手续费配置
        String key = "CHARGRING_WEB_CONFIG_" + player.getPlayerInfo().getSiteId();
        ChargringWebConfig chargringWebConfig;
        if (redisUtil.hasKey(key)) {
            chargringWebConfig = (ChargringWebConfig) redisUtil.get(key);
        } else {
            chargringWebConfig = chargringWebConfigMapper.selectById(player.getAgentId());
            if (chargringWebConfig != null) {
                redisUtil.set(key, chargringWebConfig);
            }
        }

        if (chargringWebConfig != null) {
            if (chargringWebConfig.getMinAmount() != null
                    && chargringWebConfig.getMinAmount().compareTo(BigDecimal.ZERO) > 0
                    && takeWithdrawalOrderInDto.getTake_money().compareTo(chargringWebConfig.getMinAmount()) < 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1028);
            }

            if (chargringWebConfig.getMaxAmount() != null
                    && chargringWebConfig.getMaxAmount().compareTo(BigDecimal.ZERO) > 0
                    && takeWithdrawalOrderInDto.getTake_money().compareTo(chargringWebConfig.getMaxAmount()) > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1028);
            }

            if (chargringWebConfig.getWithdrawNum() != null && chargringWebConfig.getWithdrawNum() > 0) {
                LocalDateTime start = LocalDateTime.now().with(LocalTime.MIN);
                LocalDateTime end = LocalDateTime.now().with(LocalTime.MAX);
                Long limitInfo = brazilTranscationLogInfoMapper.selectCount(
                        new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                                .eq(BrazilTranscationLogInfo::getAgentId, player.getAgentId())
                                .eq(BrazilTranscationLogInfo::getPlayerId, player.getPlayerId())
                                .eq(BrazilTranscationLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                                .eq(BrazilTranscationLogInfo::getOperateStatus, BaseConstants.COMMON_ORDER_STATUS_SUCCESS)
                                .between(BrazilTranscationLogInfo::getOperateTime, start, end));
                if (limitInfo >= chargringWebConfig.getWithdrawNum()) {
                    throw new ServiceBaseException("今日提现已达上限!");
                }
            }

            LocalTime now = LocalTime.now();
            DateTimeFormatter localTimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
            if (StringUtils.isNotEmpty(chargringWebConfig.getStartTime())) {
                LocalTime start = LocalTime.parse(chargringWebConfig.getStartTime(), localTimeFormat);
                if (start.isAfter(now)) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1027);
                }
            }
            if (StringUtils.isNotEmpty(chargringWebConfig.getEndTime())) {
                LocalTime end = LocalTime.parse(chargringWebConfig.getEndTime(), localTimeFormat);
                if (end.isBefore(now)) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1027);
                }
            }
        }
        // 设置订单id
        String txId = MD5Util.MD5Encode(player.getPlayerId() + ":" + new Date().getTime(), "utf8");
        if (txId.length() >= 30) {
            txId = txId.substring(0, 29);
        }
        // 更新钱包数据-下分
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setTransactionId(txId);
        opPlayerBalanceInDto.setPlayerId(player.getPlayerId());
        opPlayerBalanceInDto.setAgentId(player.getAgentId());
        opPlayerBalanceInDto.setOpAmount(takeWithdrawalOrderInDto.getTake_money().negate());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_WITHDRAW);
        //提现金额取整操作
        opPlayerBalanceInDto.setOpAmount(opPlayerBalanceInDto.getOpAmount().setScale(2, RoundingMode.DOWN));
        opPlayerBalanceInDto.setOperateSource("玩家提现");
        OpPlayerBalanceOutDto outDto = playerWalletInfoService.opPlayerWithdrawalMoney(opPlayerBalanceInDto);
        QueryDwDetailInfoOutDto bankWithdrawalOrder;
        if (takeWithdrawalOrderInDto.getTake_type() != null && takeWithdrawalOrderInDto.getTake_type() == 1) {
            bankWithdrawalOrder = createVirtualWithdrawalOrder(takeWithdrawalOrderInDto, playerInfo, outDto, txId);
        } else {
            bankWithdrawalOrder = createBankWithdrawalOrder(takeWithdrawalOrderInDto, playerInfo, outDto, txId, chargringWebConfig);
        }
        //订单推送
        bankWithdrawalOrder.setAgentId(player.getAgentId());
    }

    @Override
    public Object selectElectricityOutDtoList() {
        return electricityMapper.selectElectricityOutDtoList(ThreadLocalUserData.getAgent().getSiteId(), ThreadLocalUserData.getUser().getAgentId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startCharging(ElectricityInDto electricityInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        ElectricityDto electricityDto = electricityMapper.selectById(electricityInDto.getId(), ThreadLocalUserData.getAgent().getSiteId(), ThreadLocalUserData.getUser().getAgentId());
        if (ObjectUtils.isEmpty(electricityDto)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4017);
        }

        if (electricityDto.getStatus() == null || !electricityDto.getStatus().equals(1)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4018);
        }

        if (electricityDto.getIsFreeze() != null && electricityDto.getIsFreeze()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4024);
        }

        electricityInDto.setAmount(electricityInDto.getPreAmount().setScale(2, RoundingMode.DOWN));
        electricityInDto.setPreAmount(electricityInDto.getPreAmount().setScale(2, RoundingMode.DOWN));

        if (electricityInDto.getPreAmount().compareTo(BigDecimal.ZERO) < 1 || electricityInDto.getAmount().compareTo(BigDecimal.ZERO) < 1) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1001);
        }

        ElectricityPilePlayer electricityPilePlayer = new ElectricityPilePlayer();
        electricityPilePlayer.setAgentId(player.getAgentId());
        electricityPilePlayer.setPlayerId(player.getPlayerId());
        electricityPilePlayer.setPlayerName(player.getCustId());
        electricityPilePlayer.setElectricityId(electricityDto.getId());
        // 设置订单号
        String txId = MD5Util.MD5Encode(player.getPlayerId() + ":" + new Date().getTime(), "utf8");
        electricityPilePlayer.setTransactionId(txId);
        electricityPilePlayer.setElectricityAmount(electricityDto.getAmount());
        electricityPilePlayer.setAmount(electricityInDto.getAmount());
        electricityPilePlayer.setPreAmount(electricityInDto.getPreAmount());
        electricityPilePlayer.setRemainingAmount(electricityInDto.getPreAmount());
        electricityPilePlayer.setCreateTime(new Date());
        electricityPilePlayer.setSiteId(ThreadLocalUserData.getAgent().getSiteId());
        if (electricityInDto.getType().equals(1)) {
            Date date = new Date();
            electricityPilePlayer.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_SUCCESS);
            electricityPilePlayer.setStartTime(getOffsetTimeRandom(date, 3, 5));
//            electricityPilePlayer.setEndTime(getOffsetTimeRandom(date, 30, 120));
            electricityPilePlayer.setElectricityType(electricityInDto.getType());
            electricityPilePlayer.setOperatorAccount(player.getCustId());
            electricityPilePlayer.setOperatorTime(date);
        } else if (electricityInDto.getType().equals(2)) {
            electricityPilePlayer.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
            electricityPilePlayer.setElectricityType(electricityInDto.getType());
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4019);
        }
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setPlayerId(player.getPlayerId());
        opPlayerBalanceInDto.setAgentId(player.getAgentId());
        opPlayerBalanceInDto.setOpAmount(electricityInDto.getPreAmount().negate());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_PREPAID_DEDUCTION);
        opPlayerBalanceInDto.setOperateSource("充电预存");
        opPlayerBalanceInDto.setTransactionId(txId);
        opPlayerBalanceInDto.setOperator(String.valueOf(player.getPlayerId()));
        //修改余额
        playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        //修改电桩状态
        electricityMapper.updateById(electricityDto.getId());
        //订单添加
        electricityPilePlayerMapper.insert(electricityPilePlayer);
        if (electricityInDto.getType().equals(2)) {
            redisUtil.set("ELECTRICITY_PILE_PLAYER:" + electricityPilePlayer.getAgentId() + ":" + electricityPilePlayer.getId(), electricityPilePlayer);
            if (ThreadLocalUserData.getAgent().getRootAgentId() != null && !Objects.equals(electricityPilePlayer.getAgentId(), ThreadLocalUserData.getAgent().getRootAgentId())) {
                redisUtil.set("ELECTRICITY_PILE_PLAYER:" + ThreadLocalUserData.getAgent().getRootAgentId() + ":" + electricityPilePlayer.getId(), electricityPilePlayer);
            }
        }
    }

    @Override
    public Object chargingOrder(ChargingOrderInDto chargingOrderInDto) {
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery2(0);
        if (chargingOrderInDto.getType().equals(2)) {
            timeQuery = TimeQueryUtil.timeQuery2(1);
        }
        return electricityMapper.chargingOrder(ThreadLocalUserData.getUser().getPlayerId(), timeQuery.getStartTime() + " 00:00:00", timeQuery.getEndTime() + " 23:59:59");
    }

    @Override
    public Object chargingOrderTotal(ChargingOrderInfo chargingOrderInfo) {
        try {
            if (StringUtils.isNotEmpty(chargingOrderInfo.getStartTime()) && StringUtils.isNotEmpty(chargingOrderInfo.getEndTime())) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String start = sdf.format(sdf.parse(chargingOrderInfo.getStartTime()));
                String end = sdf.format(sdf.parse(chargingOrderInfo.getEndTime()));
                chargingOrderInfo.setStartTime(start);
                chargingOrderInfo.setEndTime(end);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return takeOrderMapper.chargingOrderTotal(ThreadLocalUserData.getUser().getPlayerId(),
                chargingOrderInfo.getStatus(),
                chargingOrderInfo.getStartTime(),
                chargingOrderInfo.getEndTime());
    }

    @Override
    public Object chargingOrderList(ChargingOrderInfo chargingOrderInfo) {
        IPage<ChargingOrderInfoOutDto> page = new Page<>(chargingOrderInfo.getPage(), 10);
        try {
            if (StringUtils.isNotEmpty(chargingOrderInfo.getStartTime()) && StringUtils.isNotEmpty(chargingOrderInfo.getEndTime())) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String start = sdf.format(sdf.parse(chargingOrderInfo.getStartTime()));
                String end = sdf.format(sdf.parse(chargingOrderInfo.getEndTime()));
                chargingOrderInfo.setStartTime(start);
                chargingOrderInfo.setEndTime(end);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return takeOrderMapper.chargingOrderList(page,
                chargingOrderInfo.getStatus(),
                ThreadLocalUserData.getUser().getPlayerId(),
                chargingOrderInfo.getStartTime(),
                chargingOrderInfo.getEndTime());
    }

    private QueryDwDetailInfoOutDto queryProcessingOrder() {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        QueryDwDetailInfoOutDto dto = null;
        // 查询银行交易记录
        BrazilTranscationLogInfo logInfo = brazilTranscationLogInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                        .eq(BrazilTranscationLogInfo::getAgentId, player.getAgentId())
                        .eq(BrazilTranscationLogInfo::getPlayerId, player.getPlayerId())
                        .eq(BrazilTranscationLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                        .eq(BrazilTranscationLogInfo::getOperateStatus, BaseConstants.COMMON_ORDER_STATUS_WAIT)
                        .last(" limit 1 ")
        );
        if (logInfo != null) {
            dto = new QueryDwDetailInfoOutDto(logInfo);
        }
        if (dto == null) {
            BrazilVirtualExchangeLogInfo virtualExchangeLogInfo = brazilVirtualExchangeLogInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilVirtualExchangeLogInfo>()
                            .eq(BrazilVirtualExchangeLogInfo::getAgentId, player.getAgentId())
                            .eq(BrazilVirtualExchangeLogInfo::getPlayerId, player.getPlayerId())
                            .eq(BrazilVirtualExchangeLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                            .eq(BrazilVirtualExchangeLogInfo::getOperateStatus, BaseConstants.COMMON_ORDER_STATUS_WAIT)
                            .last(" limit 1 ")
            );
            if (virtualExchangeLogInfo != null) {
                dto = new QueryDwDetailInfoOutDto(virtualExchangeLogInfo);
            }

        }

        if (dto != null) {
            return dto;
        }
        return null;
    }

    private QueryDwDetailInfoOutDto createBankWithdrawalOrder(TakeWithdrawalOrderInDto takeWithdrawalOrderInDto,
                                                              BrazilPlayerInfo player,
                                                              OpPlayerBalanceOutDto outDto,
                                                              String txId,
                                                              ChargringWebConfig chargringWebConfig) {
        Date reqDate = new Date();
        // 获取校验玩家的银行卡信息
        BrazilPlayerAttachBankInfo playerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getPlayerId, player.getId())
                        .eq(BrazilPlayerAttachBankInfo::getId, takeWithdrawalOrderInDto.getBankId())
                        .last(" limit 1 "));
        if (playerAttachBankInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1041);
        }

        BigDecimal operateAmount = takeWithdrawalOrderInDto.getTake_money();
        BigDecimal exchangeFee = BigDecimal.ZERO;
        BigDecimal exchangeDeductionFee = BigDecimal.ZERO;
        BigDecimal operateRealAmount = takeWithdrawalOrderInDto.getTake_money();
        if (chargringWebConfig != null && chargringWebConfig.getWithdrawRate() != null && chargringWebConfig.getWithdrawRate().compareTo(BigDecimal.ZERO) > 0) {
            exchangeFee = chargringWebConfig.getWithdrawRate();
            exchangeDeductionFee = operateAmount.multiply(exchangeFee).setScale(2, RoundingMode.UP);
            operateRealAmount = operateAmount.subtract(exchangeDeductionFee);
        }
        // 生成订单信息
        BrazilTranscationLogInfo log = new BrazilTranscationLogInfo();
        log.setOperateTime(reqDate);
        log.setPlayerId(player.getId());
        log.setAgentId(player.getAgentId());
        log.setPlayerAccount(player.getCustId());
        log.setCurrency(player.getCurrencyCode());
        log.setOrderType(BaseConstants.DW_COMMON_WITHDRAW);
        log.setOperateAfterBalance(outDto.getAfterBalance());
        log.setOperateBeforeBalance(outDto.getBeforeBalance());
        log.setChannelType(playerAttachBankInfo.getChannelType());
        log.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        // 玩家银行信息
        if (playerAttachBankInfo.getChannelType().equals("bank")) {
            log.setTargetSourceBank(playerAttachBankInfo.getBankAddress());
        } else {
            log.setTargetSourceBank(playerAttachBankInfo.getBankName());
        }
        log.setTargetSourceBankAccountName(playerAttachBankInfo.getRealName());
        log.setTargetSourceBankAccountNum(playerAttachBankInfo.getBankCode());
        log.setTransactionId(txId);
        log.setProcessGroupIdx(player.getPlayerGroup());

        BigDecimal totalIn = BigDecimal.ZERO;
        BigDecimal totalOut = takeWithdrawalOrderInDto.getTake_money();
        if (player.getTotalin() != null) {
            totalIn = totalIn.add(player.getTotalin());
        }

        if (player.getTotalout() != null) {
            totalOut = totalOut.add(player.getTotalout());
        }
        log.setRiskOrder(totalOut.compareTo(totalIn.multiply(new BigDecimal(3))) > -1);
        //提现费率
        log.setExchangeFee(exchangeFee);
        //提现手续费
        log.setExchangeDeductionFee(exchangeDeductionFee);
        // 申请金额
        log.setOperateAmount(operateAmount);
        // 实际应该打款金额
        log.setOperateRealAmount(operateRealAmount);
        log.setPlayerIp(ThreadLocalUserData.getUserIp());
        brazilTranscationLogInfoMapper.insert(log);
        return new QueryDwDetailInfoOutDto(log);
    }


    private QueryDwDetailInfoOutDto createVirtualWithdrawalOrder(TakeWithdrawalOrderInDto dto, BrazilPlayerInfo player, OpPlayerBalanceOutDto outDto, String txid) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        Date reqDate = new Date();
        // 获取校验玩家的银行卡信息
        BrazilPlayerAttachVirtualInfo brazilPlayerAttachVirtualInfo = brazilPlayerAttachVirtualInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                        .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, player.getId())
                        .eq(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal, true)
                        .last(" limit 1 "));
        if (brazilPlayerAttachVirtualInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1045);
        }
        BrazilVirtualExchangeLogInfo brazilVirtualExchangeLogInfo = new BrazilVirtualExchangeLogInfo();
        brazilVirtualExchangeLogInfo.setAgentId(agent.getId());
        brazilVirtualExchangeLogInfo.setPlayerId(player.getId());
        brazilVirtualExchangeLogInfo.setPlayerAccount(player.getCustId());
        brazilVirtualExchangeLogInfo.setOrderType(BaseConstants.DW_COMMON_WITHDRAW);
        brazilVirtualExchangeLogInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        brazilVirtualExchangeLogInfo.setOperateTime(reqDate);
        brazilVirtualExchangeLogInfo.setVirtualProtocolType(brazilPlayerAttachVirtualInfo.getVirtualProtocolType());

        brazilVirtualExchangeLogInfo.setCurrencyOut("USDT");
        brazilVirtualExchangeLogInfo.setCurrencyIn(player.getCurrencyCode());

        // 判断配置的是实际汇率（用户自定义）2 还是 实时汇率 1
        BigDecimal exchangeRate = new BigDecimal(4.15);
        brazilVirtualExchangeLogInfo.setExchangeRate(exchangeRate);
        brazilVirtualExchangeLogInfo.setWithdrawFee(BigDecimal.ZERO);
        // 设置玩家到账地址
        brazilVirtualExchangeLogInfo.setTargetSourceAddress(brazilPlayerAttachVirtualInfo.getAddress());
        brazilVirtualExchangeLogInfo.setExchangeFeeRate(BigDecimal.ZERO);
        brazilVirtualExchangeLogInfo.setExchangeFee(BigDecimal.ZERO);
        // 手续费小于提现手续费免费额度
        brazilVirtualExchangeLogInfo.setWithdrawDeductionFee(BigDecimal.ZERO);
        // 真实给玩家的 = 真实金额 - (提现手续费 - 提现抵扣手续费) - 兑换手续费
        brazilVirtualExchangeLogInfo.setOperateAmount(
                dto.getTake_money()
                        .subtract(brazilVirtualExchangeLogInfo.getWithdrawFee()
                                .subtract(brazilVirtualExchangeLogInfo.getWithdrawDeductionFee())
                                .subtract(brazilVirtualExchangeLogInfo.getExchangeFee())));
        brazilVirtualExchangeLogInfo.setOperateBeforeBalance(outDto.getBeforeBalance());
        brazilVirtualExchangeLogInfo.setOperateAfterBalance(outDto.getAfterBalance());
        // 真实给玩家的 * 汇率计算虚拟货币
        BigDecimal multiply = brazilVirtualExchangeLogInfo.getOperateAmount().divide(brazilVirtualExchangeLogInfo.getExchangeRate(), 2, BigDecimal.ROUND_DOWN);
        // 真实给玩家的虚拟币数量
        brazilVirtualExchangeLogInfo.setOperateRealAmount(multiply);
        brazilVirtualExchangeLogInfo.setTransactionId(txid);
        brazilVirtualExchangeLogInfo.setProcessGroupIdx(player.getPlayerGroup());
        brazilVirtualExchangeLogInfo.setPlayerIp(ThreadLocalUserData.getUserIp());
        brazilVirtualExchangeLogInfoMapper.insert(brazilVirtualExchangeLogInfo);
        return new QueryDwDetailInfoOutDto(brazilVirtualExchangeLogInfo);
    }

    private static Date getOffsetTimeRandom(Date now, int min, int max) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        int randomMinutes = ThreadLocalRandom.current().nextInt(min, max + 1);
        calendar.add(Calendar.MINUTE, randomMinutes);
        return calendar.getTime();
    }
}
