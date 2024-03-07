package com.game.business.rebateConfiguration.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RebateBenefitInfoDto {

    @ApiModelProperty(value = "返奖金额")
    private BigDecimal referralAmount;

    @ApiModelProperty(value = "打码金额")
    private BigDecimal codedAmount;

    @ApiModelProperty(value = "投注金额")
    private BigDecimal amount;
}
