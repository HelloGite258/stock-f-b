package com.game.business.bettingOnWheels.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LotteryOutDto {
    @ApiModelProperty(value = "奖励金额")
    private BigDecimal rewardMoney;

    @ApiModelProperty(value = "奖励类型")
    private Integer rewardType;
}
