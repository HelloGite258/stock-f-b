package com.game.business.verificationOfWithdrawalLog.service;

import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilVerificationOfWithdrawalLog;

import java.math.BigDecimal;

public interface VerificationOfWithdrawalLogService {

    /**
     * 增加玩家的提现要求打码标准
     *
     * @param agentId                代理id
     * @param playerId               玩家id
     * @param rewardMoney            赠送彩金
     * @param rewardMoneyRate        赠送彩金比例
     * @param rate                   打码倍数
     * @param isWithdrawDisabled
     */
    void upVerificationOfWithdrawal(Long agentId,
                                    Long playerId,
                                    BigDecimal rewardMoney,
                                    BigDecimal rewardMoneyRate,
                                    BigDecimal rate,
                                    Integer carouseType,
                                    Boolean isWithdrawDisabled);


    /**
     * 增加玩家的提现要求打码标准
     *
     * @param agentId                代理id
     * @param playerId               玩家id
     * @param operateAmount          源金额/充值金额
     * @param rewardMoney            赠送彩金
     * @param rewardMoneyRate        赠送彩金比例
     * @param rate                   打码倍数
     * @param isWithdrawDisabled
     */
    void upVerificationOfWithdrawal(Long agentId,
                                    Long playerId,
                                    BigDecimal operateAmount,
                                    BigDecimal rewardMoney,
                                    BigDecimal rewardMoneyRate,
                                    BigDecimal rate,
                                    Integer carouseType,
                                    Boolean isWithdrawDisabled);

    /**
     * 查询3天内最近的一条打码限制任务
     * @param playerId
     * @param agentId
     * @return
     */
    BrazilVerificationOfWithdrawalLog queryLastWithdrawDisabledLog(Long playerId,Long agentId);


    BigDecimal buildWithdrawVerifyLog(BrazilPlayerInfo playerInfo);

}
