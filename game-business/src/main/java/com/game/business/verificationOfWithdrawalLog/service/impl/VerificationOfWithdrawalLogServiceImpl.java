package com.game.business.verificationOfWithdrawalLog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilVerificationOfWithdrawalLog;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilVerificationOfWithdrawalLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

@Service
public class VerificationOfWithdrawalLogServiceImpl implements VerificationOfWithdrawalLogService {

    @Resource
    private BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;
    @Resource
    BrazilVerificationOfWithdrawalLogMapper brazilVerificationOfWithdrawalLogMapper;

    /**
     * 增加玩家的提现要求打码标准
     *
     * @param agentId       代理id
     * @param playerId      玩家id
     * @param rewardMoney   赠送彩金/增加打码金额
     * @param rate          码率
     * @param carouseType   活动类型
     * @param isWithdrawDisabled   是否系统生成打码
     */
    @Override
    public void upVerificationOfWithdrawal(Long agentId,
                                           Long playerId,
                                           BigDecimal rewardMoney,
                                           BigDecimal rewardMoneyRate,
                                           BigDecimal rate,
                                           Integer carouseType,
                                           Boolean isWithdrawDisabled) {
        BrazilVerificationOfWithdrawalLog brazilVerificationOfWithdrawalLog = new BrazilVerificationOfWithdrawalLog();
        brazilVerificationOfWithdrawalLog.setAgentId(agentId);
        brazilVerificationOfWithdrawalLog.setPlayerId(playerId);
        brazilVerificationOfWithdrawalLog.setOperateTime(new Date());
        brazilVerificationOfWithdrawalLog.setRewardMoney(rewardMoney);
        brazilVerificationOfWithdrawalLog.setRewardMoneyRate(rewardMoneyRate);
        brazilVerificationOfWithdrawalLog.setRate(rate);
        brazilVerificationOfWithdrawalLog.setCarouseType(carouseType);
        // 计算打码值
        BigDecimal value=rate.compareTo(BigDecimal.ZERO)==1?rewardMoney.multiply(rate):rewardMoney;
        brazilVerificationOfWithdrawalLog.setVerificationValue(value);

        brazilVerificationOfWithdrawalLog.setIsWithdrawDisabledStatus(isWithdrawDisabled);

        brazilVerificationOfWithdrawalLogMapper.insert(brazilVerificationOfWithdrawalLog);
        //更新玩家的打码值
        brazilPlayerWalletInfoMapper.addPlayerWithdrawLimitValue(value,playerId);
    }

    @Override
    public void upVerificationOfWithdrawal(Long agentId, Long playerId, BigDecimal operateAmount, BigDecimal rewardMoney, BigDecimal rewardMoneyRate, BigDecimal rate, Integer carouseType, Boolean isWithdrawDisabled) {
        BrazilVerificationOfWithdrawalLog brazilVerificationOfWithdrawalLog = new BrazilVerificationOfWithdrawalLog();
        brazilVerificationOfWithdrawalLog.setAgentId(agentId);
        brazilVerificationOfWithdrawalLog.setPlayerId(playerId);
        brazilVerificationOfWithdrawalLog.setOperateTime(new Date());
        brazilVerificationOfWithdrawalLog.setOperateAmount(operateAmount);
        brazilVerificationOfWithdrawalLog.setRewardMoney(rewardMoney);
        brazilVerificationOfWithdrawalLog.setRewardMoneyRate(rewardMoneyRate);
        brazilVerificationOfWithdrawalLog.setRate(rate);
        brazilVerificationOfWithdrawalLog.setCarouseType(carouseType);
        // 计算打码值
        BigDecimal value=rate.compareTo(BigDecimal.ZERO)==1?rewardMoney.multiply(rate):rewardMoney;
        brazilVerificationOfWithdrawalLog.setVerificationValue(value);

        brazilVerificationOfWithdrawalLog.setIsWithdrawDisabledStatus(isWithdrawDisabled);

        brazilVerificationOfWithdrawalLogMapper.insert(brazilVerificationOfWithdrawalLog);
        //更新玩家的打码值
        brazilPlayerWalletInfoMapper.addPlayerWithdrawLimitValue(value,playerId);
    }

    @Override
    public BrazilVerificationOfWithdrawalLog queryLastWithdrawDisabledLog(Long playerId, Long agentId) {
        Date endDate=new Date();
        Date startDate= new Date(endDate.getTime()-(3600*24*3*1000));
        return brazilVerificationOfWithdrawalLogMapper.selectOne(
                new LambdaQueryWrapper<BrazilVerificationOfWithdrawalLog>()
                        .eq(BrazilVerificationOfWithdrawalLog::getPlayerId,playerId)
                        .eq(BrazilVerificationOfWithdrawalLog::getAgentId,agentId)
                        .eq(BrazilVerificationOfWithdrawalLog::getIsWithdrawDisabledStatus,true)
                        .between(BrazilVerificationOfWithdrawalLog::getOperateTime,startDate,endDate)
                        .orderByDesc(BrazilVerificationOfWithdrawalLog::getOperateTime)
                        .last(" limit 1 ")
        );
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public BigDecimal buildWithdrawVerifyLog(BrazilPlayerInfo playerInfo) {
        //获取上一次生成的打码限制任务
        BrazilVerificationOfWithdrawalLog log=this.queryLastWithdrawDisabledLog(playerInfo.getId(),playerInfo.getAgentId());
        BigDecimal randomNum;
        if(log!=null){
            BigDecimal startVal=log.getVerificationValue().subtract(new BigDecimal("5"));
            if(startVal.compareTo(new BigDecimal("10"))<1){
                startVal=new BigDecimal("10");
            }
            if(startVal.compareTo(log.getVerificationValue())>-1){
                log.setVerificationValue(new BigDecimal("100"));
            }
            randomNum = RandomUtils.makeRandom( Float.parseFloat(startVal.toString()), Float.parseFloat(log.getVerificationValue().toString()),3);
        }else{
            randomNum = RandomUtils.makeRandom( Float.parseFloat("30"),Float.parseFloat("100"),3);
        }
        //增加打码
        this.upVerificationOfWithdrawal(
                playerInfo.getAgentId(),
                playerInfo.getId(),
                randomNum,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                0,
                true);
        return randomNum;
    }

}
