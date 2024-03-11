package com.game.probabilityRandom;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProbabilityRandomOutDto {
    public ProbabilityRandomOutDto(BigDecimal rewardAmount, BigDecimal probabilityOfWinning, Integer rewardType, BigDecimal betAmountLimit) {
        this.rewardAmount = rewardAmount;
        this.probabilityOfWinning = probabilityOfWinning;
        this.rewardType = rewardType;
        this.betAmountLimit = betAmountLimit;
    }

    //中奖金额
    private BigDecimal rewardAmount;

    //权重区间
    private BigDecimal probabilityOfWinning;

    //奖励类型
    private Integer rewardType;

    //打码倍数
    private BigDecimal betAmountLimit;

}
