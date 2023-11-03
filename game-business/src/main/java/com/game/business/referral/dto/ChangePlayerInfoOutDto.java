package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChangePlayerInfoOutDto {

    @ApiModelProperty(value = "玩家账号")
    private String custId;

    @ApiModelProperty(value = "总投注")
    private BigDecimal operateAmountMoney;

    @ApiModelProperty(value = "总盈利")
    private BigDecimal accumulatedRebateMoney;
}
