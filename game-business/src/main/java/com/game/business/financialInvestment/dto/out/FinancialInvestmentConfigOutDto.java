package com.game.business.financialInvestment.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class FinancialInvestmentConfigOutDto {
    @ApiModelProperty(value = "回报周期")
    private Integer rebateCycle;

    @ApiModelProperty(value = "回报倍率")
    private BigDecimal rebate;
}
