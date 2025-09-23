package com.game.brazil.game.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TotalDepositParamDto {
    /**
     * 要求累充金额
     */
    BigDecimal accumulatedAmount;
    /**
     * 赠送奖励金额
     */
    BigDecimal rewardMoney;

    /**
     * 条件限制-打码倍数
     */
    BigDecimal betAmountLimit;
    /**
     * 当前状态-0不可领取 1待领取 2已领取
     */
    Integer rewardStatus=0;

    @JsonIgnore
    Long id ;
}
