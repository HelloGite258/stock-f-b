package com.game.business.freeSpins.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class FreeTurntableRewardsOutDto {
    @ApiModelProperty(value = "摇奖次数")
    private Integer orderNumber = 0;

    @ApiModelProperty(value = "下次摇奖时间")
    private Long nextLotteryTime;

    @ApiModelProperty(value = "中奖金额")
    private BigDecimal requiredAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "奖励类型")
    private Integer rewardType = -1;
}
