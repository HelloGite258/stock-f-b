package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/15
 */
@Data
public class RechargeStatisticsSummaryOutDto {
    @ApiModelProperty(value = "充值总额")
    private BigDecimal totalRechargeAmount;

    @ApiModelProperty(value = "提款总额")
    private BigDecimal totalWithdrawalAmount;

    @ApiModelProperty(value = "已存款数量")
    private Integer depositedQuantity;

    @ApiModelProperty(value = "注册人数")
    private Integer enrollment;
}
