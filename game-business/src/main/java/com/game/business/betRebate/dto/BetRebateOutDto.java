package com.game.business.betRebate.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BetRebateOutDto {
    @ApiModelProperty(value = "奖励等级")
    private Integer rewardLevel;

    @ApiModelProperty(value = "投注金额")
    private BigDecimal depositAmountLimit;

    @ApiModelProperty(value = "奖励金额")
    private BigDecimal rewardMoney;

    @ApiModelProperty(value = "投注状态")
    private Boolean bindingStatus = false;

    @ApiModelProperty(value = "领取状态")
    private Boolean claimStatus = false;
}
