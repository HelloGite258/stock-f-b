package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/15
 */
@Data
public class PlayerSubordinateSummaryOutDto {

    @ApiModelProperty(value = "直接充值总额")
    private BigDecimal directRechargeAmount;

    @ApiModelProperty(value = "直接充值次数")
    private BigDecimal directRechargeTimes;

    @ApiModelProperty(value = "其他充值总额")
    private BigDecimal otherRechargeAmount;

    @ApiModelProperty(value = "其他充值次数")
    private BigDecimal otherRechargeTimes;

    @ApiModelProperty(value = "总充值总额")
    private BigDecimal totalRechargeAmount;

    @ApiModelProperty(value = "总充值次数")
    private BigDecimal totalRechargeTimes;

    @ApiModelProperty(value = "首冲人数")
    private Integer totalRechargeSum;

    @ApiModelProperty(value = "首冲金额")
    private BigDecimal directFirstRechargeAmount;

    @ApiModelProperty(value = "直接首冲金额")
    private BigDecimal directFirstDepositAmount;

    @ApiModelProperty(value = "总充值人数")
    private Integer totalSum;
}
