package com.game.brazil.take;


import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.config.SystemConfigService;
import com.game.brazil.take.dto.*;
import com.game.business.base.job.common.CommonService;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.business.transaction.dto.WithdrawalInDto;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.StringUtils;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.apache.commons.lang3.ObjectUtils;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.brazil.exchangeRate.dto.GetExchangeRateDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.dto.VerificationOfWithdrawalValueMapOutDto;
import org.jeecg.modules.system.dto.br.QueryWithdrawStaticPlayerDto;
import org.jeecg.modules.system.entity.br.BrazilPlayerGameLog;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.entity.brazil.gglGame.GglGameLog;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.br.BrazilPlayerGameLogMapper;
import org.jeecg.modules.system.mapper.brazil.currency.entity.CurrencyInfo;
import org.jeecg.modules.system.mapper.brazil.gglGame.GglGameLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class TakeOrderServiceImpl implements TakeOrderService {

    @Resource
    private BrazilVerificationOfWithdrawalLogMapper brazilVerificationOfWithdrawalLogMapper;

    @Resource
    private BrazilVerificationOfWithdrawalLogMapper verificationOfWithdrawalLogMapper;

    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    private CommonService commonService;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private BrazilPlayerGameLogMapper brazilPlayerGameLogMapper;

    @Resource
    private BrazilPlayerFakeMapper brazilPlayerFakeMapper;

    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;

    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;

    @Resource
    GglGameLogMapper gglGameLogMapper;

    @Override
    public List<TakeOrderOutDto> takeGameAddHistory() {
        List<TakeOrderOutDto> list = new ArrayList<>();
        List<BrazilVerificationOfWithdrawalLog> brazilVerificationOfWithdrawalLogs = brazilVerificationOfWithdrawalLogMapper.selectList(new LambdaQueryWrapper<BrazilVerificationOfWithdrawalLog>()
                .eq(BrazilVerificationOfWithdrawalLog::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilVerificationOfWithdrawalLog::getIsWithdrawDisabledStatus, false));
        VerificationOfWithdrawalValueMapOutDto verificationOfWithdrawalValue = verificationOfWithdrawalLogMapper.getVerificationOfWithdrawalValue(ThreadLocalUserData.getUser().getPlayerId(), null);
        brazilVerificationOfWithdrawalLogs.forEach(brazilVerificationOfWithdrawalLog -> {
            TakeOrderOutDto takeOrderOutDto = new TakeOrderOutDto();
            takeOrderOutDto.setTask_name("add_money");
            takeOrderOutDto.setBefore_take_game(brazilVerificationOfWithdrawalLog.getVerificationValue());
            takeOrderOutDto.setNew_take_game(verificationOfWithdrawalValue.getTotal());
            list.add(takeOrderOutDto);
        });
        return list;
    }

    @Override
    public TakeOrderDto takeGameAddHistory2() {
        TakeOrderDto takeOrderDto = new TakeOrderDto();
        List<BrazilVerificationOfWithdrawalLog> brazilVerificationOfWithdrawalLogs = brazilVerificationOfWithdrawalLogMapper.selectList(new LambdaQueryWrapper<BrazilVerificationOfWithdrawalLog>()
                .eq(BrazilVerificationOfWithdrawalLog::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilVerificationOfWithdrawalLog::getIsWithdrawDisabledStatus, false));
        VerificationOfWithdrawalValueMapOutDto verificationOfWithdrawalValue = verificationOfWithdrawalLogMapper.getVerificationOfWithdrawalValue(ThreadLocalUserData.getUser().getPlayerId(), null);
        if (verificationOfWithdrawalValue != null && verificationOfWithdrawalValue.getTotal() != null) {
            takeOrderDto.setRemaining_coding_tasks(verificationOfWithdrawalValue.getTotal());
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        brazilVerificationOfWithdrawalLogs.forEach(brazilVerificationOfWithdrawalLog -> {
            TakeOrderOutDto takeOrderOutDto = new TakeOrderOutDto();
            takeOrderOutDto.setTask_name(String.valueOf(brazilVerificationOfWithdrawalLog.getCarouseType()));
            takeOrderOutDto.setCreate_time(dateFormat.format(brazilVerificationOfWithdrawalLog.getOperateTime()));
            takeOrderOutDto.setBefore_take_game(brazilVerificationOfWithdrawalLog.getOperateAmount());
            takeOrderOutDto.setGiveaway_Amount(brazilVerificationOfWithdrawalLog.getRewardMoney());
            takeOrderOutDto.setNew_take_game(brazilVerificationOfWithdrawalLog.getVerificationValue());
            takeOrderDto.getTakeOrderOutDtos().add(takeOrderOutDto);
        });
        return takeOrderDto;
    }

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
            BigDecimal runningWaterMultiples;
            if (takeOrderInDto.getType().equals("2")) {
                BrazilPlayerFake brazilPlayerFake = brazilPlayerFakeMapper.selectById(ThreadLocalUserData.getUser().getPlayerId());
                if (brazilPlayerFake != null && brazilPlayerFake.getWithdrawFakeData() && brazilPlayerFake.getRunningWaterMultiples() != null) {
                    runningWaterMultiples = brazilPlayerFake.getRunningWaterMultiples();
                } else {
                    runningWaterMultiples = BigDecimal.ONE;
                }
            } else {
                runningWaterMultiples = BigDecimal.ONE;
            }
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
            BigDecimal runningWaterMultiples;
            if (takeOrderInDto.getType().equals("2")) {
                BrazilPlayerFake brazilPlayerFake = brazilPlayerFakeMapper.selectById(ThreadLocalUserData.getUser().getPlayerId());
                if (brazilPlayerFake != null && brazilPlayerFake.getWithdrawFakeData() && brazilPlayerFake.getRunningWaterMultiples() != null) {
                    runningWaterMultiples = brazilPlayerFake.getRunningWaterMultiples();
                } else {
                    runningWaterMultiples = BigDecimal.ONE;
                }
            } else {
                runningWaterMultiples = BigDecimal.ONE;
            }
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
//        if (playerInfo.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1088);
//        }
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

        //测试玩家不限制提现金额
        if (playerInfo.getPlayerRole() == null || !playerInfo.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)) {
            // 限额判断
            //获取系统配置-最低提现
            JSONObject baseConfig = systemConfigService.getSystemConfig(ThreadLocalUserData.getAgent().getSiteId(), "baseConfig");
            BigDecimal minWithdrawAmount = baseConfig.getBigDecimal("min_withdraw_amount");
            if (minWithdrawAmount != null && takeWithdrawalOrderInDto.getTake_money().compareTo(minWithdrawAmount) < 0) {
                throw new ServiceBaseException("O valor do saque não pode ser inferior a 10 " + minWithdrawAmount);
            }
        }

        // 获取玩家vip等级配置信息
        BrazilPlayerVipInfo brazilPlayerVipInfo = brazilPlayerVipInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                .eq(BrazilPlayerVipInfo::getVipLevel, playerInfo.getStatus())
                .eq(BrazilPlayerVipInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                .last(" LIMIT 1"));

        //博主不效验提现次数
        if (playerInfo.getPlayerRole() == null || (playerInfo.getPlayerRole() != 3 && !playerInfo.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST))) {
            if (brazilPlayerVipInfo == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1048);
            }
            //判断单笔提现金额
            if (takeWithdrawalOrderInDto.getTake_money().compareTo(brazilPlayerVipInfo.getWithdrawMaxAmountOnce()) > 0) {
                throw new ServiceBaseException("O valor da retirada excede " + brazilPlayerVipInfo.getWithdrawMaxAmountOnce());
            }
            //判断总计提现金额是否超过
            //总提现+当前提现金额
            BigDecimal totalWithdraw = playerInfo.getTotalout().add(takeWithdrawalOrderInDto.getTake_money());
            if (totalWithdraw.compareTo(brazilPlayerVipInfo.getWithdrawMaxAmount()) > 0) {
                throw new ServiceBaseException("O valor acumulado da retirada excede " + brazilPlayerVipInfo.getWithdrawMaxAmount());
            }

            //当日提现次数判断
            QueryWithdrawStaticPlayerDto staticPlayerDto = brazilTranscationLogInfoMapper.queryWithdrawStaticPlayerInfo(
                    playerInfo.getId(), TimeUtils.getNowTime()
            );
            if (staticPlayerDto != null) {
                if (staticPlayerDto.getWithdrawNum() != null && staticPlayerDto.getWithdrawNum() >= brazilPlayerVipInfo.getWithdrawNum()) {
                    throw new ServiceBaseException(String.format("%s retiradas foram feitas hoje", brazilPlayerVipInfo.getWithdrawNum()));
                }
                if (staticPlayerDto.getWithdrawAmountToday() != null) {
                    BigDecimal totalWithdrawAmount = staticPlayerDto.getWithdrawAmountToday().add(takeWithdrawalOrderInDto.getTake_money());
                    if (totalWithdrawAmount.compareTo(brazilPlayerVipInfo.getWithdrawMaxAmountDay()) == 1) {
                        throw new ServiceBaseException("O valor total da retirada hoje ultrapassa " + brazilPlayerVipInfo.getWithdrawMaxAmountDay());
                    }
                }
            }
        }
        // 校验提现时间是否允许
//        BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(playerInfo.getAgentId(), 1);
//        LocalTime now = LocalTime.now();
//        DateTimeFormatter localTimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
//        if (limitInfo.getWithdrawStartTime() != null) {
//            LocalTime start = LocalTime.parse(limitInfo.getWithdrawStartTime(), localTimeFormat);
//            if (start.isAfter(now)) {
//                throw new ServiceBaseException(ServiceErrorCode.ERROR1027);
//            }
//        }
//        if (limitInfo.getWithdrawEndTime() != null) {
//            LocalTime end = LocalTime.parse(limitInfo.getWithdrawEndTime(), localTimeFormat);
//            if (end.isBefore(now)) {
//                throw new ServiceBaseException(ServiceErrorCode.ERROR1027);
//            }
//        }
//        // 限额判断
//        if (limitInfo.getWithdrawMin().compareTo(takeWithdrawalOrderInDto.getTake_money()) > 0) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1028);
//        }
//        if (limitInfo.getWithdrawMax().compareTo(takeWithdrawalOrderInDto.getTake_money()) < 0) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1028);
//        }

        // 校验打码值
        VerificationOfWithdrawalValueMapOutDto verificationOfWithdrawalValue = verificationOfWithdrawalLogMapper.getVerificationOfWithdrawalValue(playerInfo.getId(), player.getAgentId());
        if (verificationOfWithdrawalValue.getTotal().compareTo(BigDecimal.ZERO) > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1029.toString(), verificationOfWithdrawalValue.getTotal().toString());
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
        opPlayerBalanceInDto.setOpAmount(opPlayerBalanceInDto.getOpAmount().setScale(2, BigDecimal.ROUND_DOWN));
        opPlayerBalanceInDto.setOperateSource("玩家提现");
        OpPlayerBalanceOutDto outDto = playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        QueryDwDetailInfoOutDto bankWithdrawalOrder;
        if(takeWithdrawalOrderInDto.getTake_type()!=null && takeWithdrawalOrderInDto.getTake_type()==1){
            bankWithdrawalOrder=createVirtualWithdrawalOrder(takeWithdrawalOrderInDto,playerInfo,brazilPlayerVipInfo,outDto,txId);
        }else{
            bankWithdrawalOrder = createBankWithdrawalOrder(takeWithdrawalOrderInDto, playerInfo, brazilPlayerVipInfo, outDto, txId);
        }
        //订单推送
        bankWithdrawalOrder.setAgentId(player.getAgentId());
        bankWithdrawalOrder.setWorkerId(player.getPlayerInfo().getWorkerId());
        commonService.pushOrder(bankWithdrawalOrder);
    }

    @Override
    public OrderOutDto bettingHistory(TakeOrderInDto takeOrderInDto) {
        OrderOutDto orderOutDto = new OrderOutDto();
        if (takeOrderInDto.getType().equals("0") || takeOrderInDto.getType().equals("1")) {
            TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(takeOrderInDto.getTime());
            List<BrazilPlayerGameLog> list = brazilPlayerGameLogMapper.selectList(new LambdaQueryWrapper<BrazilPlayerGameLog>()
                    .eq(BrazilPlayerGameLog::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                    .between(BrazilPlayerGameLog::getBetTime, TimeQueryUtil.getTimestampInMillis(timeQuery.getStartTime() + " 00:00:00"), TimeQueryUtil.getTimestampInMillis(timeQuery.getEndTime() + " 23:59:59"))
                    .orderByDesc(BrazilPlayerGameLog::getBetTime));
            if (list != null && !list.isEmpty()) {
                BigDecimal runningWaterMultiples;
                BrazilPlayerFake brazilPlayerFake = brazilPlayerFakeMapper.selectById(ThreadLocalUserData.getUser().getPlayerId());
                if (brazilPlayerFake != null && brazilPlayerFake.getWaterFakeData() && brazilPlayerFake.getRunningWaterMultiples() != null) {
                    runningWaterMultiples = brazilPlayerFake.getRunningWaterMultiples();
                } else {
                    runningWaterMultiples = BigDecimal.ONE;
                }
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                list.forEach(brazilPlayerGameLog -> {
                    BigDecimal winAmount = brazilPlayerGameLog.getWinAmount().multiply(runningWaterMultiples);
                    OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
                    //投注金额
                    orderHistoryOutDto.setMoney(brazilPlayerGameLog.getBetAmount());
                    //派彩金额
                    orderHistoryOutDto.setTrue_money(winAmount);
                    //投注时间
                    orderHistoryOutDto.setCreate_time(dateFormat.format(brazilPlayerGameLog.getBetTime()));
                    //投注单号
                    orderHistoryOutDto.setAdd_order(brazilPlayerGameLog.getBetId());
                    //派彩单号
                    orderHistoryOutDto.setTake_order(brazilPlayerGameLog.getParentBetId());
                    orderOutDto.getList().add(orderHistoryOutDto);
                    //投注总金额
                    orderOutDto.setTake_total(orderOutDto.getTake_total().add(brazilPlayerGameLog.getBetAmount()));
                    //派彩总金额
                    orderOutDto.setTotal_add(orderOutDto.getTotal_add().add(winAmount));
                });
                orderOutDto.setTake_profit(orderOutDto.getTotal_add().subtract(orderOutDto.getTake_total()));
            }
        }

        return orderOutDto;
    }

    @Override
    public OrderOutDto bettingHistoryGgl(TakeOrderInDto takeOrderInDto) {
        OrderOutDto orderOutDto = new OrderOutDto();
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(takeOrderInDto.getTime());
        List<GglGameLog> list = gglGameLogMapper.selectList(new LambdaQueryWrapper<GglGameLog>()
                .eq(GglGameLog::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .between(GglGameLog::getGameDate, timeQuery.getStartTime(), timeQuery.getEndTime())
                .orderByDesc(GglGameLog::getGameTime));
        if (list != null && !list.isEmpty()) {
            BigDecimal runningWaterMultiples;
            BrazilPlayerFake brazilPlayerFake = brazilPlayerFakeMapper.selectById(ThreadLocalUserData.getUser().getPlayerId());
            if (brazilPlayerFake != null && brazilPlayerFake.getWaterFakeData() && brazilPlayerFake.getRunningWaterMultiples() != null) {
                runningWaterMultiples = brazilPlayerFake.getRunningWaterMultiples();
            } else {
                runningWaterMultiples = BigDecimal.ONE;
            }
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            list.forEach(gglGameLog -> {
                BigDecimal winAmount = gglGameLog.getPayoffAmount().multiply(runningWaterMultiples);
                OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
                //投注金额
                orderHistoryOutDto.setMoney(gglGameLog.getBetAmount());
                //派彩金额
                orderHistoryOutDto.setTrue_money(winAmount);
                //投注时间
                orderHistoryOutDto.setCreate_time(dateFormat.format(gglGameLog.getGameTime()));
                //投注单号
                orderHistoryOutDto.setAdd_order(gglGameLog.getTxid());
                //派彩单号
                orderHistoryOutDto.setTake_order(gglGameLog.getTxid());
                orderOutDto.getList().add(orderHistoryOutDto);
                //投注总金额
                orderOutDto.setTake_total(orderOutDto.getTake_total().add(gglGameLog.getBetAmount()));
                //派彩总金额
                orderOutDto.setTotal_add(orderOutDto.getTotal_add().add(winAmount));
            });
            orderOutDto.setTake_profit(orderOutDto.getTotal_add().subtract(orderOutDto.getTake_total()));
        }
        return orderOutDto;
    }

    private QueryDwDetailInfoOutDto queryProcessingOrder() {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        QueryDwDetailInfoOutDto dto=null;
        // 查询银行交易记录
        BrazilTranscationLogInfo logInfo = brazilTranscationLogInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                        .eq(BrazilTranscationLogInfo::getAgentId, player.getAgentId())
                        .eq(BrazilTranscationLogInfo::getPlayerId, player.getPlayerId())
                        .eq(BrazilTranscationLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                        .eq(BrazilTranscationLogInfo::getOperateStatus, BaseConstants.COMMON_ORDER_STATUS_WAIT)
                        .last(" limit 1 ")
        );
        if(logInfo!=null){
            dto= new QueryDwDetailInfoOutDto(logInfo);
        }
        if(dto==null){
            BrazilVirtualExchangeLogInfo virtualExchangeLogInfo = brazilVirtualExchangeLogInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilVirtualExchangeLogInfo>()
                            .eq(BrazilVirtualExchangeLogInfo::getAgentId, player.getAgentId())
                            .eq(BrazilVirtualExchangeLogInfo::getPlayerId, player.getPlayerId())
                            .eq(BrazilVirtualExchangeLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                            .eq(BrazilVirtualExchangeLogInfo::getOperateStatus, BaseConstants.COMMON_ORDER_STATUS_WAIT)
                            .last(" limit 1 ")
            );
            if(virtualExchangeLogInfo!=null){
                dto= new QueryDwDetailInfoOutDto(virtualExchangeLogInfo);
            }

        }

        if (dto != null) {
            return dto;
        }
        return null;
    }

    private QueryDwDetailInfoOutDto createBankWithdrawalOrder(TakeWithdrawalOrderInDto takeWithdrawalOrderInDto, BrazilPlayerInfo player, BrazilPlayerVipInfo brazilPlayerVipInfo, OpPlayerBalanceOutDto outDto, String txid) {
        Date reqDate = new Date();
        // 获取校验玩家的银行卡信息
        BrazilPlayerAttachBankInfo playerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getPlayerId, player.getId())
                        .eq(BrazilPlayerAttachBankInfo::getDefaultWithdrawal, true)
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
        log.setTargetSourceBankAccountPix(playerAttachBankInfo.getPix());
        log.setTransactionId(txid);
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

        // 设置提现手续费
        BigDecimal withdrawFree = takeWithdrawalOrderInDto.getTake_money().multiply(brazilPlayerVipInfo.getCommission()
                .divide(new BigDecimal(100), 4, RoundingMode.UNNECESSARY));
        if (withdrawFree.compareTo(BigDecimal.ZERO) == 1) {
            BrazilPlayerWalletInfo playerWalletInfo = playerWalletInfoService.getOne(new LambdaQueryWrapper<BrazilPlayerWalletInfo>()
                    .eq(BrazilPlayerWalletInfo::getPlayerId, player.getId())
                    .last(" FOR UPDATE"));

            // 如果手续费大于提现手续费免费额度
            if (withdrawFree.compareTo(playerWalletInfo.getWithdrawalFreeLimit()) == 1) {
                if (playerWalletInfo.getWithdrawalFreeLimit().compareTo(BigDecimal.ZERO) == 1) {
                    log.setExchangeDeductionFee(playerWalletInfo.getWithdrawalFreeLimit());
                    playerWalletInfo.setWithdrawalFreeLimit(BigDecimal.ZERO);
                    playerWalletInfoService.updateById(playerWalletInfo);
                }

            } else {
                // 手续费小于提现手续费免费额度
                log.setExchangeDeductionFee(withdrawFree);
                playerWalletInfo.setWithdrawalFreeLimit(playerWalletInfo.getWithdrawalFreeLimit().subtract(withdrawFree));
                playerWalletInfoService.updateById(playerWalletInfo);
            }
        }
        log.setExchangeFee(withdrawFree);
        log.setExchangeFeeOdd(brazilPlayerVipInfo.getCommission());
        // 实际金额 - 提现手续费
        log.setOperateRealAmount(takeWithdrawalOrderInDto.getTake_money().subtract(withdrawFree));
        // 实际金额 - 提现手续费
        log.setOperateAmount(takeWithdrawalOrderInDto.getTake_money());
        log.setPlayerIp(ThreadLocalUserData.getUserIp());
        brazilTranscationLogInfoMapper.insert(log);
        return new QueryDwDetailInfoOutDto(log);
    }


    private QueryDwDetailInfoOutDto createVirtualWithdrawalOrder(TakeWithdrawalOrderInDto dto, BrazilPlayerInfo player, BrazilPlayerVipInfo brazilPlayerVipInfo, OpPlayerBalanceOutDto outDto, String txid) {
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

        BigDecimal exchangeRate=new BigDecimal(4.15);
        brazilVirtualExchangeLogInfo.setExchangeRate(exchangeRate);
        // 设置玩家到账地址
        brazilVirtualExchangeLogInfo.setTargetSourceAddress(brazilPlayerAttachVirtualInfo.getAddress());
        // 设置兑换手续费
        BigDecimal exchangeFree = dto.getTake_money()
                .multiply(exchangeRate.divide(new BigDecimal(100), 4, RoundingMode.HALF_UP));
        brazilVirtualExchangeLogInfo.setExchangeFeeRate(BigDecimal.ZERO);
        brazilVirtualExchangeLogInfo.setExchangeFee(BigDecimal.ZERO);

        // 设置提现手续费
        BigDecimal withdrawFree = dto.getTake_money().multiply(brazilPlayerVipInfo.getCommission()
                .divide(new BigDecimal(100), 4, RoundingMode.UNNECESSARY));
        brazilVirtualExchangeLogInfo.setWithdrawFeeRate(brazilPlayerVipInfo.getCommission());
        brazilVirtualExchangeLogInfo.setWithdrawFee(withdrawFree);

        BrazilPlayerWalletInfo playerWalletInfo = playerWalletInfoService.getOne(new LambdaQueryWrapper<BrazilPlayerWalletInfo>()
                .eq(BrazilPlayerWalletInfo::getPlayerId, player.getId())
                .last(" FOR UPDATE"));

        // 校验提现额度
        if (dto.getTake_money() == null) {
            brazilVirtualExchangeLogInfo.setWithdrawDeductionFee(BigDecimal.ZERO);
        }
        // 如果手续费大于提现手续费免费额度
        else if (withdrawFree.compareTo(playerWalletInfo.getWithdrawalFreeLimit()) > 0) {
            brazilVirtualExchangeLogInfo.setWithdrawDeductionFee(playerWalletInfo.getWithdrawalFreeLimit());
            playerWalletInfo.setWithdrawalFreeLimit(BigDecimal.ZERO);
            playerWalletInfoService.updateById(playerWalletInfo);
        } else {
            // 手续费小于提现手续费免费额度
            brazilVirtualExchangeLogInfo.setWithdrawDeductionFee(withdrawFree);
            playerWalletInfo.setWithdrawalFreeLimit(playerWalletInfo.getWithdrawalFreeLimit().subtract(withdrawFree));
            playerWalletInfoService.updateById(playerWalletInfo);
        }

        // 真实给玩家的 = 真实金额 - (提现手续费 - 提现抵扣手续费) - 兑换手续费
        brazilVirtualExchangeLogInfo.setOperateAmount(
                dto.getTake_money()
                        .subtract(brazilVirtualExchangeLogInfo.getWithdrawFee().subtract(brazilVirtualExchangeLogInfo.getWithdrawDeductionFee())
                                .subtract(brazilVirtualExchangeLogInfo.getExchangeFee())));

        brazilVirtualExchangeLogInfo.setOperateBeforeBalance(outDto.getBeforeBalance());
        brazilVirtualExchangeLogInfo.setOperateAfterBalance(outDto.getAfterBalance());
        // 真实给玩家的 * 汇率计算虚拟货币
        BigDecimal multiply = brazilVirtualExchangeLogInfo.getOperateAmount().divide(brazilVirtualExchangeLogInfo.getExchangeRate(),2,BigDecimal.ROUND_DOWN);
        // 真实给玩家的虚拟币数量
        brazilVirtualExchangeLogInfo.setOperateRealAmount(multiply);
        brazilVirtualExchangeLogInfo.setTransactionId(txid);
        brazilVirtualExchangeLogInfo.setProcessGroupIdx(player.getPlayerGroup());
        brazilVirtualExchangeLogInfo.setPlayerIp(ThreadLocalUserData.getUserIp());
//        brazilVirtualExchangeLogInfo.setDeviceId(ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        brazilVirtualExchangeLogInfoMapper.insert(brazilVirtualExchangeLogInfo);

        return new QueryDwDetailInfoOutDto(brazilVirtualExchangeLogInfo);
    }
}
