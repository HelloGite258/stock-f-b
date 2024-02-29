package com.game.business.depositBonus.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Annd
 */
@Data
public class DepositBonusOutDto {

    @ApiModelProperty(value = "充值金额")
    BigDecimal depositAmountLimit;

    @ApiModelProperty(value = "奖励金额")
    BigDecimal rewardMoney;

    @ApiModelProperty(value = "充值状态")
    private Boolean bindingStatus = false;

    @ApiModelProperty(value = "领取状态")
    private Boolean claimStatus = false;
}
