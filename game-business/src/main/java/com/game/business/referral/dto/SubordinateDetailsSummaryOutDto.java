package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/15
 */
@Data
public class SubordinateDetailsSummaryOutDto {
    @ApiModelProperty(value = "投注总额")
    private BigDecimal totalBettingAmount;

    @ApiModelProperty(value = "返利总额")
    private BigDecimal totalRebateAmount;

    @ApiModelProperty(value = "直接投注总额")
    private BigDecimal directBettingAmount;

    @ApiModelProperty(value = "直接返利总额")
    private BigDecimal directRebateAmount;

    @ApiModelProperty(value = "其他投注总额")
    private BigDecimal otherBettingAmount;

    @ApiModelProperty(value = "其他返利总额")
    private BigDecimal otherRebateAmount;

}
