package com.game.business.freeSpins.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FreeTurntableRewardsOutDto {
    @ApiModelProperty(value = "下次摇奖时间")
    private LocalDateTime nextLotteryTime;

    @ApiModelProperty(value = "中奖金额")
    private BigDecimal requiredAmount;

    @ApiModelProperty(value = "奖励类型")
    private Integer rewardType;
}
