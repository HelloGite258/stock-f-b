package com.game.brazil.take;

import com.YLZ.game.constants.BaseConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.take.dto.*;
import com.game.brazil.channel.dto.QueryDwDetailInfoOutDto;
import com.game.brazil.take.mapper.ElectricityMapper;
import com.game.brazil.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.StringUtils;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.apache.commons.lang3.ObjectUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.entity.chargring.ElectricityPilePlayer;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.chargring.ElectricityPilePlayerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TakeOrderServiceImpl implements TakeOrderService {

    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;

    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;

    @Resource
    private ElectricityMapper electricityMapper;

    @Resource
    private ElectricityPilePlayerMapper electricityPilePlayerMapper;

    @Override
    public OrderOutDto orderHistory(TakeOrderInDto takeOrderInDto) {
        OrderOutDto orderOutDto = new OrderOutDto();
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(takeOrderInDto.getTime());
        List<BrazilTranscationLogInfo> list = brazilTranscationLogInfoMapper.selectList(new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                .eq(BrazilTranscationLogInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilTranscationLogInfo::getOrderType, takeOrderInDto.getType())
                .between(BrazilTranscationLogInfo::getOperateTime, timeQuery.getStartTime() + " 00:00:00", timeQuery.getEndTime() + " 23:59:59")
                .orderByDesc(BrazilTranscationLogInfo::getId)
        );
        if (list != null && !list.isEmpty()) {
            BigDecimal runningWaterMultiples = BigDecimal.ONE;
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            list.forEach(brazilTranscationLogInfo -> {
                OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
                if (brazilTranscationLogInfo.getOperateTime() != null) {
                    orderHistoryOutDto.setCreate_time(dateFormat.format(brazilTranscationLogInfo.getOperateTime()));
                }
                BigDecimal operateAmount = brazilTranscationLogInfo.getOperateAmount().multiply(runningWaterMultiples);
                orderHistoryOutDto.setAdd_order(brazilTranscationLogInfo.getTransactionId());
                orderHistoryOutDto.setTake_order(brazilTranscationLogInfo.getThirdTransactionId());
                orderHistoryOutDto.setMoney(operateAmount);
                orderHistoryOutDto.setStatus(brazilTranscationLogInfo.getOperateStatus());
                if (takeOrderInDto.getType().equals("1")) {
                    if (brazilTranscationLogInfo.getOperateStatus() != null && brazilTranscationLogInfo.getOperateStatus().equals(1)) {
                        orderOutDto.setTotal_add(orderOutDto.getTotal_add().add(operateAmount));
                    }
                } else if (takeOrderInDto.getType().equals("2")) {
                    orderHistoryOutDto.setCard(brazilTranscationLogInfo.getTargetSourceBankAccountNum().substring(0, 4) + "****");
                    if (brazilTranscationLogInfo.getOperateStatus() != null && brazilTranscationLogInfo.getOperateStatus().equals(1)) {
                        orderOutDto.setTake_total(orderOutDto.getTake_total().add(operateAmount));
                    }
                    orderHistoryOutDto.setTrue_money(brazilTranscationLogInfo.getOperateRealAmount().multiply(runningWaterMultiples));
                }
                orderOutDto.getList().add(orderHistoryOutDto);
            });
        }
        return orderOutDto;
    }

    @Override
    public OrderOutDto orderUsdtHistory(TakeOrderInDto takeOrderInDto) {
        OrderOutDto orderOutDto = new OrderOutDto();
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(takeOrderInDto.getTime());
        List<BrazilVirtualExchangeLogInfo> list = brazilVirtualExchangeLogInfoMapper.selectList(new LambdaQueryWrapper<BrazilVirtualExchangeLogInfo>()
                .eq(BrazilVirtualExchangeLogInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilVirtualExchangeLogInfo::getOrderType, takeOrderInDto.getType())
                .between(BrazilVirtualExchangeLogInfo::getOperateTime, timeQuery.getStartTime() + " 00:00:00", timeQuery.getEndTime() + " 23:59:59")
                .orderByDesc(BrazilVirtualExchangeLogInfo::getId)
        );
        if (list != null && !list.isEmpty()) {
            BigDecimal runningWaterMultiples = BigDecimal.ONE;
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            list.forEach(brazilTranscationLogInfo -> {
                OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
                if (brazilTranscationLogInfo.getOperateTime() != null) {
                    orderHistoryOutDto.setCreate_time(dateFormat.format(brazilTranscationLogInfo.getOperateTime()));
                }
                BigDecimal operateAmount = brazilTranscationLogInfo.getOperateAmount().multiply(runningWaterMultiples);
                orderHistoryOutDto.setAdd_order(brazilTranscationLogInfo.getTransactionId());
                orderHistoryOutDto.setTake_order(brazilTranscationLogInfo.getThirdTransactionId());
                orderHistoryOutDto.setMoney(operateAmount);
                orderHistoryOutDto.setStatus(brazilTranscationLogInfo.getOperateStatus());
                if (takeOrderInDto.getType().equals("1")) {
                    if (brazilTranscationLogInfo.getOperateStatus() != null && brazilTranscationLogInfo.getOperateStatus().equals(1)) {
                        orderOutDto.setTotal_add(orderOutDto.getTotal_add().add(operateAmount));
                    }
                } else if (takeOrderInDto.getType().equals("2")) {
                    orderHistoryOutDto.setCard(brazilTranscationLogInfo.getTargetSourceAddress().substring(0, 6) + "****" + brazilTranscationLogInfo.getTargetSourceAddress().substring(brazilTranscationLogInfo.getTargetSourceAddress().length() - 6));
                    if (brazilTranscationLogInfo.getOperateStatus() != null && brazilTranscationLogInfo.getOperateStatus().equals(1)) {
                        orderOutDto.setTake_total(orderOutDto.getTake_total().add(operateAmount));
                    }
                    orderHistoryOutDto.setTrue_money(brazilTranscationLogInfo.getOperateRealAmount().multiply(runningWaterMultiples));
                }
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
        // 提现金额校验
        if (takeWithdrawalOrderInDto.getTake_money().compareTo(BigDecimal.ZERO) < 1) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1049);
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
        OpPlayerBalanceOutDto outDto = playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        QueryDwDetailInfoOutDto bankWithdrawalOrder;
        if (takeWithdrawalOrderInDto.getTake_type() != null && takeWithdrawalOrderInDto.getTake_type() == 1) {
            bankWithdrawalOrder = createVirtualWithdrawalOrder(takeWithdrawalOrderInDto, playerInfo, outDto, txId);
        } else {
            bankWithdrawalOrder = createBankWithdrawalOrder(takeWithdrawalOrderInDto, playerInfo, outDto, txId);
        }
        //订单推送
        bankWithdrawalOrder.setAgentId(player.getAgentId());
    }

    @Override
    public Object selectElectricityOutDtoList() {
        return electricityMapper.selectElectricityOutDtoList(ThreadLocalUserData.getAgent().getSiteId(), ThreadLocalUserData.getUser().getAgentId());
    }

    @Override
    public void startCharging(ElectricityInDto electricityInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        ElectricityDto electricityDto = electricityMapper.selectById(electricityInDto.getId(), ThreadLocalUserData.getAgent().getSiteId(), ThreadLocalUserData.getUser().getAgentId());
        if (ObjectUtils.isEmpty(electricityDto)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4017);
        }

        if (electricityDto.getStatus() == null || !electricityDto.getStatus().equals(1)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4018);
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
        electricityPilePlayer.setCreateTime(new Date());
        if (electricityInDto.getType().equals(1)) {
            Date date = new Date();
            electricityPilePlayer.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_SUCCESS);
            electricityPilePlayer.setStartTime(getOffsetTimeRandom(date, 3, 5));
            electricityPilePlayer.setEndTime(getOffsetTimeRandom(date, 30, 120));
            electricityPilePlayer.setElectricityType(electricityInDto.getType());
            electricityPilePlayer.setOperatorAccount("SYSTEM");
            electricityPilePlayer.setOperatorTime(date);
        } else if (electricityInDto.getType().equals(2)) {
            electricityPilePlayer.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
            electricityPilePlayer.setElectricityType(electricityInDto.getType());
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4019);
        }
        electricityPilePlayerMapper.insert(electricityPilePlayer);
        //修改电桩状态
        electricityMapper.updateById(electricityDto.getId());
    }

    @Override
    public Object chargingOrder(ChargingOrderInDto chargingOrderInDto) {
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery2(0);
        if (chargingOrderInDto.getType().equals(2)) {
            timeQuery = TimeQueryUtil.timeQuery2(1);
        }
        return electricityMapper.chargingOrder(ThreadLocalUserData.getUser().getPlayerId(), timeQuery.getStartTime() + " 00:00:00", timeQuery.getEndTime() + " 23:59:59");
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
                                                              String txId) {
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
        log.setTargetSourceBank(playerAttachBankInfo.getBankName());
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
        // 实际金额 - 提现手续费
        log.setOperateRealAmount(takeWithdrawalOrderInDto.getTake_money());
        // 实际金额 - 提现手续费
        log.setOperateAmount(takeWithdrawalOrderInDto.getTake_money());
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
