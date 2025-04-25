package com.game.brazil.activity;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSONObject;
import com.game.brazil.config.SystemConfigService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.WelfareDeliveryLogsService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.config.BrazilSystemConfigService;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerReferralInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Service
public class BrazilActivityServiceImpl implements BrazilActivityService{

    @Resource
    private SystemConfigService systemConfigService;
    @Resource
    WelfareDeliveryLogsService welfareDeliveryLogsService;
    @Resource
    BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;
    @Resource
    VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;
    @Resource
    WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;
    @Resource
    BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void firstDepositReward(BrazilTranscationLogInfo logInfo) {
        //获取参数配置
        JSONObject jsonObject=systemConfigService.getSystemConfig(logInfo.getAgentId());
        JSONObject depositConfig=jsonObject.getJSONObject("depositConfig");
        //最小充值金额
        BigDecimal minDeposit=depositConfig.getBigDecimal("first_deposit_reward_limit");
        //赠送百分比
        BigDecimal firstDepositRewardPercent=depositConfig.getBigDecimal("first_deposit_reward_percent");
        //最大奖励上限
        BigDecimal maxSafeAmount=depositConfig.getBigDecimal("new_user_max_safe_amount");
        //判断是否首充  金额  是否达标
        if(!logInfo.getIsFirstCharge()||firstDepositRewardPercent.compareTo(BigDecimal.ZERO)<1||logInfo.getOperateAmount().compareTo(minDeposit)==-1){
            return;
        }
        //获取玩家信息
        BrazilPlayerInfo playerInfo=brazilPlayerInfoMapper.selectById(logInfo.getPlayerId());
        //判断用户的注册ip、登录ip是否领取过一次
        Boolean isClick=welfareDeliveryLogsService.ipIsClick(logInfo.getAgentId(),logInfo.getPlayerId(),playerInfo.getRegisterIp(), WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FIRST_DEPOSIT_BONUS);
        if(isClick){
            log.error("首充奖励同ip已领取过，订单id：{}，玩家id：{}",logInfo.getId(),logInfo.getPlayerId());
            return;
        }
        //奖励金额
        BigDecimal rewardAmount =logInfo.getOperateAmount().multiply(
                firstDepositRewardPercent.divide(BigDecimal.valueOf(100), 4, BigDecimal.ROUND_HALF_DOWN)
        );
        //判断奖励金额是否大于 最大赠送金额
        if(rewardAmount.compareTo(maxSafeAmount)==1){
            rewardAmount=maxSafeAmount;
        }

        //增加领取日志
        BrazilWelfareDeliveryLogsEntity deliveryLog=new BrazilWelfareDeliveryLogsEntity();
        deliveryLog.setPlayerId(logInfo.getPlayerId());
        deliveryLog.setAgentId(logInfo.getAgentId());
        deliveryLog.setWelfareType(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FIRST_DEPOSIT_BONUS);
        deliveryLog.setOperateAmount(rewardAmount);
        deliveryLog.setStatisticalDate(LocalDate.now());
        deliveryLog.setStatisticalTime(LocalDateTime.now());
        deliveryLog.setClickTime(LocalDateTime.now());
        deliveryLog.setStatus(1);
        deliveryLog.setTxid(logInfo.getTransactionId());
        deliveryLog.setRewardLevel(1);
        deliveryLog.setClickIp(playerInfo.getRegisterIp());
        deliveryLog.setDeviceId(playerInfo.getLastLoginDevice());
        deliveryLog.setTotalDepositAmount(logInfo.getOperateAmount());
        welfareDeliveryLogsMapper.insert(deliveryLog);

        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setAgentId(logInfo.getAgentId());
        opPlayerBalanceInDto.setPlayerId(logInfo.getPlayerId());
        opPlayerBalanceInDto.setOpAmount(rewardAmount);
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_DEPOSIT_DEPOSIT_BONUS);
        opPlayerBalanceInDto.setOperator("系统自动发放");
        opPlayerBalanceInDto.setOperateSource("首充奖励");
        opPlayerBalanceInDto.setTransactionId(deliveryLog.getTxid());
        //金币 修改余额
        brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        //获取配置打码倍数
        JSONObject damaConfig=jsonObject.getJSONObject("damaConfig");
        //增加打码
        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(logInfo.getAgentId(),
                logInfo.getPlayerId(),
                rewardAmount,
                logInfo.getOperateAmount(),
                damaConfig.getBigDecimal("deposit_reward_wager_odd"),
                WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FIRST_DEPOSIT_BONUS,
                false);
        logInfo.setRewardAmount(rewardAmount);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void agentDepositReward(BrazilTranscationLogInfo logInfo) {
        //获取转介信息
        BrazilPlayerReferralInfo referralInfo=brazilPlayerReferralInfoMapper.getParentPlayer(logInfo.getPlayerId());
        //暗扣、无效 都将不返奖励
        if(referralInfo==null||!referralInfo.getAvailFlag()||referralInfo.getDeductStatus()){
            return;
        }
        //获取参数配置
        JSONObject jsonObject=systemConfigService.getSystemConfig(logInfo.getAgentId());
        JSONObject agentConfig=jsonObject.getJSONObject("agentConfig");
        //玩家最低充值
        BigDecimal agentInviteFirstDepositMin=agentConfig.getBigDecimal("agent_invite_first_deposit_min");
        //奖励金额
        BigDecimal firstDepositReward=agentConfig.getBigDecimal("agent_invite_first_deposit_reward");
        //判断是否首充  金额  是否达标
        if(!logInfo.getIsFirstCharge()||firstDepositReward.compareTo(BigDecimal.ZERO)<1||logInfo.getOperateAmount().compareTo(agentInviteFirstDepositMin)==-1){
            return;
        }
        //获取代理玩家信息
        BrazilPlayerInfo parentPlayer=brazilPlayerInfoMapper.selectById(referralInfo.getParentPlayerId());
        //获取代理玩家信息
        BrazilPlayerInfo playerInfo=brazilPlayerInfoMapper.selectById(referralInfo.getPlayerId());
        //判断用户的注册ip、登录ip是否领取过一次
        Boolean isClick=welfareDeliveryLogsService.ipIsClick(logInfo.getAgentId(),logInfo.getPlayerId(),playerInfo.getRegisterIp(), WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_REFERRAL_WHEEL);
        if(isClick){
            log.error("首充奖励同ip已领取过，订单id：{}，玩家id：{}",logInfo.getId(),logInfo.getPlayerId());
            return;
        }
        //增加领取日志
        BrazilWelfareDeliveryLogsEntity deliveryLog=new BrazilWelfareDeliveryLogsEntity();
        deliveryLog.setPlayerId(parentPlayer.getId());
        deliveryLog.setAgentId(parentPlayer.getAgentId());
        deliveryLog.setWelfareType(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_REFERRAL_WHEEL);
        deliveryLog.setOperateAmount(firstDepositReward);
        deliveryLog.setStatisticalDate(LocalDate.now());
        deliveryLog.setStatisticalTime(LocalDateTime.now());
        deliveryLog.setClickTime(LocalDateTime.now());
        deliveryLog.setStatus(0);
        deliveryLog.setTxid(logInfo.getTransactionId());
        deliveryLog.setRewardLevel(1);
        deliveryLog.setClickIp(parentPlayer.getRegisterIp());
        deliveryLog.setDeviceId(parentPlayer.getLastLoginDevice());
        deliveryLog.setTotalDepositAmount(logInfo.getOperateAmount());
        welfareDeliveryLogsMapper.insert(deliveryLog);

        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setAgentId(parentPlayer.getAgentId());
        opPlayerBalanceInDto.setPlayerId(parentPlayer.getId());
        opPlayerBalanceInDto.setOpAmount(firstDepositReward);
        opPlayerBalanceInDto.setOperateType(BaseConstants.CAROUSE_TYPE_DEPOSIT_REFERRAL_REWARD);
        opPlayerBalanceInDto.setOperator("系统自动发放");
        opPlayerBalanceInDto.setOperateSource("代理邀请奖励/首充上级奖励");
        opPlayerBalanceInDto.setTransactionId(deliveryLog.getTxid());
        //金币 修改余额
        brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        //获取配置打码倍数
        JSONObject damaConfig=jsonObject.getJSONObject("damaConfig");
        //增加打码
        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(logInfo.getAgentId(),
                logInfo.getPlayerId(),
                logInfo.getOperateAmount(),
                firstDepositReward,
                BigDecimal.ZERO,
                new BigDecimal(1),
                WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_REFERRAL_WHEEL,
                false);
        //logInfo.setRewardAmount(rewardAmount);
    }
}
