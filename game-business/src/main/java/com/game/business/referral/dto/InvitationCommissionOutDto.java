package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author lw
 * @date 2023-11-27
 */
@Data
public class InvitationCommissionOutDto {

    @ApiModelProperty(value = "佣金总额")
    private BigDecimal totalCommissionAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "收到佣金")
    private BigDecimal receiveCommission = BigDecimal.ZERO;

    @ApiModelProperty(value = "最后一次佣金")
    private BigDecimal lastCommission = BigDecimal.ZERO;
}
