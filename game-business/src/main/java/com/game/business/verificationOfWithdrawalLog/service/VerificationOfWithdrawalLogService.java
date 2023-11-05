package com.game.business.verificationOfWithdrawalLog.service;

import java.math.BigDecimal;

public interface VerificationOfWithdrawalLogService {

    /**
     * 增加玩家的提现要求打码标准
     *
     * @param agentId         代理id
     * @param playerId        玩家id
     * @param operateAmount   操作金额（充值金额）
     * @param rewardMoney     赠送彩金
     * @param rewardMoneyRate 赠送彩金比例
     * @param rate            打码倍数
     * @param welfareId       关联活动
     * @param relevancyId     关联单号 充值记录表id
     */
    void upVerificationOfWithdrawal(Long agentId, Long playerId, BigDecimal operateAmount, BigDecimal rewardMoney,
                                    BigDecimal rewardMoneyRate, BigDecimal rate, Long welfareId, Long relevancyId);

}
