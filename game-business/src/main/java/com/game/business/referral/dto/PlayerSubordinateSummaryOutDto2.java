package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlayerSubordinateSummaryOutDto2 {

    @ApiModelProperty(value = "总投注")
    private BigDecimal betSumValue;

    @ApiModelProperty(value = "提现金额")
    private BigDecimal withdrawalAmount;

    @ApiModelProperty(value = "提现次数")
    private Integer totalSum;
}
