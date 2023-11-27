package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author lw
 * @date 2023-11-27
 */
@Data
public class LowerLevelTotalBettingDataOutDto {
    @ApiModelProperty(value = "总投注")
    private BigDecimal totalBetting = BigDecimal.ZERO;

    @ApiModelProperty(value = "投注总数")
    private BigDecimal totalNumber = BigDecimal.ZERO;

    @ApiModelProperty(value = "总投注差")
    private BigDecimal totalBettingDifference = BigDecimal.ZERO;
}
