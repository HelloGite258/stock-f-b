package com.game.business.verificationOfWithdrawalLog.service.impl;

import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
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
     * @param welfareId     关联活动
     * @param relevancyId   关联单号 充值记录表id
     */
    @Override
    public void upVerificationOfWithdrawal(Long agentId, Long playerId, BigDecimal operateAmount, BigDecimal rewardMoney,
                                           BigDecimal rewardMoneyRate, BigDecimal rate, Long welfareId, Long relevancyId) {
        BrazilVerificationOfWithdrawalLog brazilVerificationOfWithdrawalLog = new BrazilVerificationOfWithdrawalLog();
        brazilVerificationOfWithdrawalLog.setAgentId(agentId);
        brazilVerificationOfWithdrawalLog.setPlayerId(playerId);
        brazilVerificationOfWithdrawalLog.setOperateTime(new Date());
        brazilVerificationOfWithdrawalLog.setOperateAmount(operateAmount);
        brazilVerificationOfWithdrawalLog.setRewardMoney(rewardMoney);
        brazilVerificationOfWithdrawalLog.setRewardMoneyRate(rewardMoneyRate);
        brazilVerificationOfWithdrawalLog.setRate(rate);
        brazilVerificationOfWithdrawalLog.setAssociateWelfare(welfareId);
        brazilVerificationOfWithdrawalLog.setRelevancyId(relevancyId);
        // 计算打码值
        BigDecimal verificationValue = operateAmount.add(rewardMoney.multiply(rate));
        if (verificationValue.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        brazilVerificationOfWithdrawalLog.setVerificationValue(verificationValue);
        brazilVerificationOfWithdrawalLog.setUnFinishVerificationValue(verificationValue);
        brazilVerificationOfWithdrawalLogMapper.insert(brazilVerificationOfWithdrawalLog);
    }

}
