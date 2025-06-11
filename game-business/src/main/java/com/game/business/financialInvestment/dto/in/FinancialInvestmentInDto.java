package com.game.business.financialInvestment.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class FinancialInvestmentInDto {
    @NotNull
    @ApiModelProperty(value = "活动类型")
    private Integer activityType;

    @ApiModelProperty(value = "充值渠道")
    private Long payType;
}
