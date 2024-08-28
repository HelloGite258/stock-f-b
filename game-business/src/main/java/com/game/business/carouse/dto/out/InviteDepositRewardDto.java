package com.game.business.carouse.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InviteDepositRewardDto {
    @ApiModelProperty(value = "已领取奖励金额")
    BigDecimal receivedRewardAmount;
    @ApiModelProperty(value = "已领取奖励金额的源充值金额")
    BigDecimal receiveDepositAmount;
}
