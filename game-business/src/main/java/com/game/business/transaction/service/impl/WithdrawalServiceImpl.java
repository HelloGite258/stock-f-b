package com.game.business.transaction.service.impl;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bankInfo.BankInfoService;
import com.game.business.base.job.common.CommonService;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.business.transaction.dto.WithdrawalInDto;
import com.game.business.transaction.dto.WithdrawalRequiredOutDto;
import com.game.business.transaction.mapper.TransactionMapper;
import com.game.business.transaction.service.DepositService;
import com.game.business.transaction.service.WithdrawalService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.common.constant.StaticConstant;
import com.game.utils.login.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.ExchangeRate;
import com.game.utils.MD5Util;
import com.game.utils.StringUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.jeecg.modules.brazil.exchangeRate.dto.GetExchangeRateDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.dto.VerificationOfWithdrawalValueMapOutDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.currency.entity.CurrencyInfo;
import org.jeecg.modules.system.mapper.brazil.currency.mapper.BrazilCurrencyInfoMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Service
@Slf4j
public class WithdrawalServiceImpl implements WithdrawalService {

    @Resource
    ExchangeRate exchangeRate;
    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;
    @Resource
    private BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;
    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;
    @Resource
    private BankInfoService bankInfoService;
    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;
    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;
    @Resource
    private BrazilVirtualPayConfigInfoMapper brazilVirtualPayConfigInfoMapper;
    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;
    @Resource
    private BrazilCurrencyInfoMapper brazilCurrencyInfoMapper;
    @Resource
    private TransactionMapper transactionMapper;
    @Resource
    private BrazilPlayerInfoMapper playerInfoMapper;
    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;
    @Resource
    private BrazilVerificationOfWithdrawalLogMapper verificationOfWithdrawalLogMapper;

    @Resource
    BrazilVerificationOfWithdrawalConfigMapper brazilVerificationOfWithdrawalConfigMapper;
    @Resource
    BrazilPlayerAffiliateInfoMapper brazilPlayerAffiliateInfoMapper;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;
    @Resource
    private RestTemplate restTemplate;
    @Value("${game.pixPayBaseUrl}")
    String pixPayBaseUrl;

    @Resource
    CommonService commonService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QueryDwDetailInfoOutDto subWithdrawal(WithdrawalInDto dto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        if (player == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        if (playerInfo.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1088);
        }
        if (playerInfo.getMobile() == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1052);
        }
        // 提现金额校验
        if (dto.getWithdrawalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1049);
        }
        String url = "account=" + playerInfo.getAccountId() + "&password=" + dto.getSecurityPassword() + "&salt" + playerInfo.getSalt();
        String securityPassword = MD5Util.MD5Encode(url, "utf8");
        // 校验安全密码
        if (StringUtils.isNotEmpty(dto.getSecurityPassword())) {
            if (StringUtils.isEmpty(playerInfo.getSecurityPassword())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1070);
            }
            if (!securityPassword.equals(playerInfo.getSecurityPassword())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1071);
            }
        }
        // 获取玩家vip等级
        BrazilPlayerVipInfo brazilPlayerVipInfo = brazilPlayerVipInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                .le(BrazilPlayerVipInfo::getLevelUpDepositAmount, playerInfo.getGrowthValue())
                .eq(BrazilPlayerVipInfo::getAgentId, player.getAgentId())
                .orderByDesc(BrazilPlayerVipInfo::getLevelUpDepositAmount).last(" LIMIT 1"));
        if (brazilPlayerVipInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1048);
        }
        // 判断是否存在下分订单
        QueryDwDetailInfoOutDto processingOrder = this.queryProcessingOrder();
        if (processingOrder != null) {
            return processingOrder;
        }
        // 校验提现时间是否允许
        BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(playerInfo.getAgentId(), dto.getChannelType().equals("USDT") ? 2 : 1);
        LocalTime now = LocalTime.now();
        DateTimeFormatter localTimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
        if (limitInfo.getWithdrawStartTime() != null) {
            LocalTime start = LocalTime.parse(limitInfo.getWithdrawStartTime(), localTimeFormat);
            if (start.isAfter(now)) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1027);
            }
        }
        if (limitInfo.getWithdrawEndTime() != null) {
            LocalTime end = LocalTime.parse(limitInfo.getWithdrawEndTime(), localTimeFormat);
            if (end.isBefore(now)) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1027);
            }
        }
        // 限额判断
        if (limitInfo.getWithdrawMin().compareTo(dto.getWithdrawalAmount()) > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1028);
        }
        if (limitInfo.getWithdrawMax().compareTo(dto.getWithdrawalAmount()) < 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1028);
        }
        //博主玩家不校验打码
        if (playerInfo.getPlayerRole() == null || playerInfo.getPlayerRole() != 3) {
            //必须充值校验
            if (playerInfo.getTotalin() == null || playerInfo.getTotalin().compareTo(BigDecimal.ZERO) < 1) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1077);
            }
        }
        // 校验打码值
        VerificationOfWithdrawalValueMapOutDto verificationOfWithdrawalValue = verificationOfWithdrawalLogMapper.getVerificationOfWithdrawalValue(playerInfo.getId(), player.getAgentId());
        if (verificationOfWithdrawalValue.getTotal().compareTo(BigDecimal.ZERO) > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1029.toString(), verificationOfWithdrawalValue.getTotal().toString());
        }
        //判断是否开启了提现打码限制-如果开启则会一直生成打码需求 无法提现
        BrazilVerificationOfWithdrawalConfig withdrawalConfig = brazilVerificationOfWithdrawalConfigMapper.selectOne(
                new LambdaQueryWrapper<BrazilVerificationOfWithdrawalConfig>()
                        .eq(BrazilVerificationOfWithdrawalConfig::getAgentId, playerInfo.getAgentId())
        );
        if (withdrawalConfig != null && withdrawalConfig.getWithdrawDisabledStatus()) {
            //随机生成一个打码任务单
            BigDecimal num = verificationOfWithdrawalLogService.buildWithdrawVerifyLog(playerInfo);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1029.toString(), num.toString());
        }
        //个人打码限制
        BrazilPlayerAffiliateInfo playerAffiliateInfo = brazilPlayerAffiliateInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAffiliateInfo>()
                        .eq(BrazilPlayerAffiliateInfo::getPlayerId, playerInfo.getId())
        );
        if (playerAffiliateInfo != null && playerAffiliateInfo.getWithdrawDisabledStatus()) {
            //随机生成一个打码任务单
            BigDecimal num = verificationOfWithdrawalLogService.buildWithdrawVerifyLog(playerInfo);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1029.toString(), num.toString());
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
        opPlayerBalanceInDto.setOpAmount(dto.getWithdrawalAmount().negate());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_WITHDRAW);
        QueryDwDetailInfoOutDto bankWithdrawalOrder;
        // 判断创建银行卡提现订单还是虚拟钱包提现订单
        if (dto.getChannelType().equals("USDT")) {
            opPlayerBalanceInDto.setOperateSource("Player Withdraw USDT");
            OpPlayerBalanceOutDto outDto = playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
            bankWithdrawalOrder = createVirtualWithdrawalOrder(dto, playerInfo, brazilPlayerVipInfo, outDto, txId);
        } else if (dto.getChannelType().equals("BANK")
                || dto.getChannelType().contains("PIX")
                || dto.getChannelType().equals("PAY")
                || dto.getChannelType().contains("VNPAY1")
                || dto.getChannelType().equals("PAY2")
                || dto.getChannelType().indexOf("PAY3") != -1
                || dto.getChannelType().equals("PAY4-PaySmile")) {
            //提现金额取整操作
            opPlayerBalanceInDto.setOpAmount(opPlayerBalanceInDto.getOpAmount().setScale(2, BigDecimal.ROUND_DOWN));
            opPlayerBalanceInDto.setOperateSource("Player Withdraw");
            OpPlayerBalanceOutDto outDto = playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
            if (dto.getChannelType().equals("PAY2")) {//判断手机号邮箱是否为空
                if ((StringUtils.isBlank(player.getPlayerInfo().getMobile()) || player.getPlayerInfo().getMobile().length() < 10) || StringUtils.isBlank(player.getPlayerInfo().getMailAddress())) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1102);
                }
            }
            //判断手机号是否为空
            if (dto.getChannelType().indexOf("PAY3") != -1) {
                if (StringUtils.isBlank(player.getPlayerInfo().getMobile()) || player.getPlayerInfo().getMobile().length() < 10) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1102);
                }
            }
            bankWithdrawalOrder = createBankWithdrawalOrder(dto, playerInfo, brazilPlayerVipInfo, outDto, txId);
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1016);
        }
        //订单推送
        bankWithdrawalOrder.setAgentId(player.getAgentId());
        commonService.pushOrder(bankWithdrawalOrder);
/*        if (playerInfo.getPlayerRole() != null && playerInfo.getPlayerRole() == 0) {
            //提现订单推送
            commonService.processOrderBatch(bankWithdrawalOrder);
        }*/
        return bankWithdrawalOrder;
    }

    public static void main(String[] args) {
        String url = "account=br0ca13d6d" + "&password=111111"  + "&salt" +"uStMgZkX";
        String securityPassword = MD5Util.MD5Encode(url, "utf8");
        log.info(securityPassword);
    }

    @Override
    public QueryDwDetailInfoOutDto queryProcessingOrder() {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        // 查询银行交易记录
        BrazilTranscationLogInfo logInfo = brazilTranscationLogInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                        .eq(BrazilTranscationLogInfo::getAgentId, player.getAgentId())
                        .eq(BrazilTranscationLogInfo::getPlayerId, player.getPlayerId())
                        .eq(BrazilTranscationLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                        .eq(BrazilTranscationLogInfo::getOperateStatus, BaseConstants.COMMON_ORDER_STATUS_WAIT)
        );
        if (logInfo != null) {
            return new QueryDwDetailInfoOutDto(logInfo);
        }
        // 查询虚拟币交易记录
        BrazilVirtualExchangeLogInfo virtualLog = brazilVirtualExchangeLogInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilVirtualExchangeLogInfo>()
                        .eq(BrazilVirtualExchangeLogInfo::getAgentId, player.getAgentId())
                        .eq(BrazilVirtualExchangeLogInfo::getPlayerId, player.getPlayerId())
                        .eq(BrazilVirtualExchangeLogInfo::getOrderType, BaseConstants.DW_COMMON_WITHDRAW)
                        .eq(BrazilVirtualExchangeLogInfo::getOperateStatus, BaseConstants.COMMON_ORDER_STATUS_WAIT)
        );
        if (virtualLog != null) {
            return new QueryDwDetailInfoOutDto(virtualLog);
        }
        return null;
    }

    private QueryDwDetailInfoOutDto createBankWithdrawalOrder(WithdrawalInDto dto, BrazilPlayerInfo player, BrazilPlayerVipInfo brazilPlayerVipInfo, OpPlayerBalanceOutDto outDto, String txid) {
        Date reqDate = new Date();
        // 获取校验玩家的银行卡信息
        BrazilPlayerAttachBankInfo playerAttachBankInfo = null;
        if (StringUtils.isNotBlank(dto.getPayId()) && !dto.getPayId().equals("0")) {
            playerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectById(dto.getPayId());
        } else {
            playerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                            .eq(BrazilPlayerAttachBankInfo::getPlayerId, player.getId())
                            .last(" limit 1 ")
            );
        }
        if (playerAttachBankInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1041);
        }
        //渠道类型不匹配
/*        if(!dto.getChannelType().equals(playerAttachBankInfo.getChannelType())){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1080);
        }*/
        // 校验对应提现银行是否可用
        if (!bankInfoService.queryWithdrawAvailable(player.getAgentId(), playerAttachBankInfo.getBankName())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1037);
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
        log.setChannelType(dto.getChannelType());
        log.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        // 玩家银行信息
        log.setTargetSourceBank(playerAttachBankInfo.getBankName());
        log.setTargetSourceBankAccountName(playerAttachBankInfo.getRealName());
        log.setTargetSourceBankAccountNum(playerAttachBankInfo.getBankCode());
        log.setTargetSourceBankAccountPix(playerAttachBankInfo.getPix());
        log.setTransactionId(txid);
        log.setProcessGroupIdx(player.getPlayerGroup());

        BigDecimal totalIn = BigDecimal.ZERO;
        BigDecimal totalOut = dto.getWithdrawalAmount();
        if (player.getTotalin() != null) {
            totalIn = totalIn.add(player.getTotalin());
        }

        if (player.getTotalout() != null) {
            totalOut = totalOut.add(player.getTotalout());
        }

        log.setRiskOrder(totalOut.compareTo(totalIn.multiply(new BigDecimal(3))) > -1);

        // 设置提现手续费
        BigDecimal withdrawFree = dto.getWithdrawalAmount().multiply(brazilPlayerVipInfo.getCommission()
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
        log.setOperateRealAmount(dto.getWithdrawalAmount().subtract(withdrawFree));
        // 实际金额 - 提现手续费
        log.setOperateAmount(dto.getWithdrawalAmount());
        log.setPlayerIp(ThreadLocalUserData.getUserIp());
        log.setDeviceId(ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        //如果类型为PIX 则请求第三方接口
        //this.reqPixChannelRequest(log,ThreadLocalUserData.getUser().getToken());
        brazilTranscationLogInfoMapper.insert(log);
        return new QueryDwDetailInfoOutDto(log);
    }

    private QueryDwDetailInfoOutDto createVirtualWithdrawalOrder(WithdrawalInDto dto, BrazilPlayerInfo player, BrazilPlayerVipInfo brazilPlayerVipInfo, OpPlayerBalanceOutDto outDto, String txid) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        Date reqDate = new Date();
        BrazilPlayerAttachVirtualInfo brazilPlayerAttachVirtualInfo = brazilPlayerAttachVirtualInfoMapper.selectById(dto.getPayId());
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
        brazilVirtualExchangeLogInfo.setVirtualProtocolType(dto.getVirtualProtocolType());

        BrazilVirtualPayConfigInfo brazilVirtualPayConfigInfo = brazilVirtualPayConfigInfoMapper.selectOne(new LambdaQueryWrapper<BrazilVirtualPayConfigInfo>()
                .eq(BrazilVirtualPayConfigInfo::getAgentId, agent.getId())
                // 2 为提款
                .eq(BrazilVirtualPayConfigInfo::getVirtualExchangeGroupType, 2));

        if (brazilVirtualPayConfigInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1046);
        }
        CurrencyInfo currencyInfo = brazilCurrencyInfoMapper.selectById(agent.getCurrency());
        brazilVirtualExchangeLogInfo.setCurrencyOut(dto.getCurrencyCode());
        brazilVirtualExchangeLogInfo.setCurrencyIn(player.getCurrencyCode());
        // 判断配置的是实际汇率（用户自定义）2 还是 实时汇率 1
        if (brazilVirtualPayConfigInfo.getVirtualExchangeType() == 1) {
            GetExchangeRateDto target = exchangeRate.getExchangeRate(currencyInfo.getCurrencyCode(), dto.getCurrencyCode());
            brazilVirtualExchangeLogInfo.setExchangeRate(target.getExchangeRate());
        } else {
            brazilVirtualExchangeLogInfo.setExchangeRate(brazilVirtualPayConfigInfo.getVirtualExchangeRealRate());
        }
        // 设置玩家到账地址
        brazilVirtualExchangeLogInfo.setTargetSourceAddress(brazilPlayerAttachVirtualInfo.getAddress());
        // 设置兑换手续费
        BigDecimal exchangeFree = dto.getWithdrawalAmount().multiply(brazilVirtualPayConfigInfo.getVirtualExchangeFeeRate()
                .divide(new BigDecimal(100), 4, RoundingMode.UNNECESSARY));
        brazilVirtualExchangeLogInfo.setExchangeFeeRate(brazilVirtualPayConfigInfo.getVirtualExchangeFeeRate());
        brazilVirtualExchangeLogInfo.setExchangeFee(exchangeFree);

        // 设置提现手续费
        BigDecimal withdrawFree = dto.getWithdrawalAmount().multiply(brazilPlayerVipInfo.getCommission()
                .divide(new BigDecimal(100), 4, RoundingMode.UNNECESSARY));
        brazilVirtualExchangeLogInfo.setWithdrawFeeRate(brazilPlayerVipInfo.getCommission());
        brazilVirtualExchangeLogInfo.setWithdrawFee(withdrawFree);

        BrazilPlayerWalletInfo playerWalletInfo = playerWalletInfoService.getOne(new LambdaQueryWrapper<BrazilPlayerWalletInfo>()
                .eq(BrazilPlayerWalletInfo::getPlayerId, player.getId())
                .last(" FOR UPDATE"));

        // 校验提现额度
        if (dto.getWithdrawalAmount() == null) {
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
                dto.getWithdrawalAmount()
                        .subtract(brazilVirtualExchangeLogInfo.getWithdrawFee().subtract(brazilVirtualExchangeLogInfo.getWithdrawDeductionFee())
                                .subtract(brazilVirtualExchangeLogInfo.getExchangeFee())));

        brazilVirtualExchangeLogInfo.setOperateBeforeBalance(outDto.getBeforeBalance());
        brazilVirtualExchangeLogInfo.setOperateAfterBalance(outDto.getAfterBalance());
        // 真实给玩家的 * 汇率计算虚拟货币
        BigDecimal multiply = brazilVirtualExchangeLogInfo.getOperateAmount().multiply(brazilVirtualExchangeLogInfo.getExchangeRate());
        // 真实给玩家的虚拟币数量
        brazilVirtualExchangeLogInfo.setOperateRealAmount(multiply.setScale(6, RoundingMode.CEILING));
        brazilVirtualExchangeLogInfo.setTransactionId(txid);
        brazilVirtualExchangeLogInfo.setProcessGroupIdx(player.getPlayerGroup());
        brazilVirtualExchangeLogInfo.setPlayerIp(ThreadLocalUserData.getUserIp());
        brazilVirtualExchangeLogInfo.setDeviceId(ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        brazilVirtualExchangeLogInfoMapper.insert(brazilVirtualExchangeLogInfo);

        return new QueryDwDetailInfoOutDto(brazilVirtualExchangeLogInfo);
    }

    @Override
    public WithdrawalRequiredOutDto getDepositWithdrawalRequired(Integer limitType) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        AgentInfo agent = ThreadLocalUserData.getAgent();
        // 校验提现时间是否允许
        BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(agent.getId(), limitType);
        WithdrawalRequiredOutDto dto = new WithdrawalRequiredOutDto();
        dto.setWithdrawalStartTime(limitInfo.getWithdrawStartTime());
        dto.setWithdrawalEndTime(limitInfo.getWithdrawEndTime());
        dto.setWithdrawalMin(limitInfo.getWithdrawMin());
        dto.setWithdrawalMax(limitInfo.getWithdrawMax());
        VerificationOfWithdrawalValueMapOutDto verificationOfWithdrawalValue = verificationOfWithdrawalLogMapper.getVerificationOfWithdrawalValue(player.getPlayerId(), agent.getId());
        dto.setTotal(verificationOfWithdrawalValue.getTotal());
//        dto.setRemainder(verificationOfWithdrawalValue.getRemainder());
        BrazilPlayerWalletInfo playerWalletInfo = playerWalletInfoService.getOne(new LambdaQueryWrapper<BrazilPlayerWalletInfo>()
                .eq(BrazilPlayerWalletInfo::getPlayerId, player.getPlayerId()));
        dto.setFreeWithdrawalFee(playerWalletInfo.getWithdrawalFreeLimit());
        List<BigDecimal> fastList = new ArrayList<>();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(limitInfo.getWithdrawFastList())) {
            String[] strs = limitInfo.getWithdrawFastList().split(",");
            for (String str : strs) {
                fastList.add(new BigDecimal(str));
            }
        }
        dto.setFastList(fastList);
        return dto;
    }

    @Override
    public WithdrawalRequiredOutDto getQueryDepositRestrictions(Integer limitType) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(agent.getId(), limitType);
        WithdrawalRequiredOutDto dto = new WithdrawalRequiredOutDto();
        dto.setDepositMin(limitInfo.getDepositMin());
        dto.setDepositMax(limitInfo.getDepositMax());
        List<BigDecimal> fastList = new ArrayList<>();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(limitInfo.getDepositFastList())) {
            String[] strs = limitInfo.getDepositFastList().split(",");
            for (String str : strs) {
                fastList.add(new BigDecimal(str));
            }
        }
        dto.setFastList(fastList);
        return dto;
    }

    public void reqPixChannelRequest(BrazilTranscationLogInfo logInfo, String token) {
        String reqUrl = pixPayBaseUrl + "/createWithdrawOrder";
        HttpHeaders headers = new HttpHeaders();
        headers.add(StaticConstant.X_ACCESS_TOKEN, token);
        HttpEntity<BrazilTranscationLogInfo> httpEntity = new HttpEntity<BrazilTranscationLogInfo>(logInfo, headers);
        try {
            ResponseEntity<JSONObject> rsp = restTemplate.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (!data.getInteger("code").equals(200)) {
                log.error("代付请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1084);
            }
            //打印回调
            log.info("*************************");
            log.info("提现回调1：{}", rsp);
            log.info("提现回调2：{}", data);
            log.info("*************************");
            data = data.getJSONObject("result");
            log.info("提现回调3：{}", data);
            logInfo.setThirdTransactionId(data.getString("dis_order_no"));
            //订单状态
            Integer status = data.getInteger("status");
            if (status == 2) {//代付成功
                logInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_SUCCESS);
                //更新玩家的总充值、总提现、流水
                playerInfoMapper.updatePlayerTotalWater(logInfo.getPlayerId(), BigDecimal.ZERO, logInfo.getOperateAmount(), 0, 1);
            } else if (status == 3 || status == 7) {
                logInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_REJECT);
                try {
                    //需要把钱退回给玩家
                    OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                    opPlayerBalanceInDto.setPlayerId(logInfo.getPlayerId());
                    opPlayerBalanceInDto.setAgentId(logInfo.getAgentId());
                    BigDecimal opAmount = logInfo.getOperateAmount();
                    opPlayerBalanceInDto.setOpAmount(opAmount);
                    opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_WITHDRAW_REJECT);
                    opPlayerBalanceInDto.setOperateSource("PIX Withdraw-Reject");
                    opPlayerBalanceInDto.setTransactionId(logInfo.getThirdTransactionId());
                    OpPlayerBalanceOutDto outDto = playerWalletInfoService.refundBalance(opPlayerBalanceInDto, logInfo.getExchangeDeductionFee());
                    logInfo.setOperateBeforeBalance(outDto.getBeforeBalance());
                    logInfo.setOperateAfterBalance(outDto.getAfterBalance());
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                    logInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_REFUND_FAIL);//系统异常,提现退还失败
                }

            }
        } catch (Exception e) {//未捕获异常不回滚
            log.error(e.getMessage(), e);
            logInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_FAIL);
            //throw new ServiceBaseException(ServiceErrorCode.ERROR1084);
        }

    }


}
