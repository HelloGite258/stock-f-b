package com.game.business.financialInvestment.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class FinancialInvestmentOutDto {
    @ApiModelProperty(value = "当前可领取金额")
    private BigDecimal receiveAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "投资金额")
    private BigDecimal investmentAmount;

    @ApiModelProperty(value = "活动类型")
    private Integer activityType;

    @ApiModelProperty(value = "投资状态")
    private Boolean investmentState = false;

    @ApiModelProperty(value = "投资回报信息")
    private List<FinancialInvestmentConfigOutDto> financialInvestmentConfigOutDtoList = new ArrayList<>();
}
