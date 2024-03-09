package com.game.business.depositWheel.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositTurntableRewardsOutDto {
    @ApiModelProperty(value = "摇奖次数")
    private Integer orderNumber = 0;

    @ApiModelProperty(value = "中奖金额")
    private BigDecimal requiredAmount;

    @ApiModelProperty(value = "奖励类型")
    private Integer rewardType;
}
