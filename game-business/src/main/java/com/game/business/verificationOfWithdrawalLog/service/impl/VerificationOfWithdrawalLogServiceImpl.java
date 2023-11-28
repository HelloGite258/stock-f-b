package com.game.business.verificationOfWithdrawalLog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.system.entity.brazil.BrazilVerificationOfWithdrawalLog;
import org.jeecg.modules.system.mapper.brazil.BrazilVerificationOfWithdrawalLogMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

@Service
public class VerificationOfWithdrawalLogServiceImpl implements VerificationOfWithdrawalLogService {

    @Resource
    BrazilVerificationOfWithdrawalLogMapper brazilVerificationOfWithdrawalLogMapper;

    /**
     * 增加玩家的提现要求打码标准
     *
     * @param agentId       代理id
     * @param playerId      玩家id
     * @param operateAmount 操作金额（充值金额）
     * @param rewardMoney   赠送彩金
     * @param rate          码率
     * @param relevancyId   关联单号 充值记录表id
     */
    @Override
    public void upVerificationOfWithdrawal(Long agentId, Long playerId, BigDecimal operateAmount, BigDecimal rewardMoney,
                                           BigDecimal rewardMoneyRate, BigDecimal rate,  Long relevancyId,Boolean isWithdrawDisabled) {
        BrazilVerificationOfWithdrawalLog brazilVerificationOfWithdrawalLog = new BrazilVerificationOfWithdrawalLog();
        brazilVerificationOfWithdrawalLog.setAgentId(agentId);
        brazilVerificationOfWithdrawalLog.setPlayerId(playerId);
        brazilVerificationOfWithdrawalLog.setOperateTime(new Date());
        brazilVerificationOfWithdrawalLog.setOperateAmount(operateAmount);
        brazilVerificationOfWithdrawalLog.setRewardMoney(rewardMoney);
        brazilVerificationOfWithdrawalLog.setRewardMoneyRate(rewardMoneyRate);
        brazilVerificationOfWithdrawalLog.setRate(rate);
//        brazilVerificationOfWithdrawalLog.setAssociateWelfare(welfareId);
        brazilVerificationOfWithdrawalLog.setRelevancyId(relevancyId);
        // 计算打码值
        BigDecimal verificationValue = operateAmount.add(rewardMoney.multiply(rate));
        if (verificationValue.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        brazilVerificationOfWithdrawalLog.setVerificationValue(verificationValue);
        brazilVerificationOfWithdrawalLog.setUnFinishVerificationValue(verificationValue);
        brazilVerificationOfWithdrawalLog.setIsWithdrawDisabledStatus(isWithdrawDisabled);
        brazilVerificationOfWithdrawalLogMapper.insert(brazilVerificationOfWithdrawalLog);
    }

    @Override
    public BrazilVerificationOfWithdrawalLog queryLastWithdrawDisabledLog(Long playerId, Long agentId) {
        Date endDate=new Date();
        Date startDate= new Date(endDate.getTime()-(3600*24*3*1000));
        BrazilVerificationOfWithdrawalLog log=brazilVerificationOfWithdrawalLogMapper.selectOne(
                new LambdaQueryWrapper<BrazilVerificationOfWithdrawalLog>()
                        .eq(BrazilVerificationOfWithdrawalLog::getPlayerId,playerId)
                        .eq(BrazilVerificationOfWithdrawalLog::getAgentId,agentId)
                        .eq(BrazilVerificationOfWithdrawalLog::getIsWithdrawDisabledStatus,true)
                        .between(BrazilVerificationOfWithdrawalLog::getOperateTime,startDate,endDate)
                        .orderByDesc(BrazilVerificationOfWithdrawalLog::getOperateTime)
                        .last(" limit 1 ")
        );
        return log;
    }

}
