package com.game.business.bettingOnWheels.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BettingOnWheelsWinningOutDto {
    @ApiModelProperty(value = "奖励金额")
    private BigDecimal rewardAmount;

    @ApiModelProperty(value = "奖励类型")
    private Integer rewardType;

    @ApiModelProperty(value = "剩余摇奖次数")
    private Integer drawsNumber = 0;
}
