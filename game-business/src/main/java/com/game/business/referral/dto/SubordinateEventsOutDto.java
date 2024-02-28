package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/3
 */
@Data
public class SubordinateEventsOutDto {

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "VIP等级")
    private Integer level;

    @ApiModelProperty(value = "总计")
    private BigDecimal total;

    @ApiModelProperty(value = "活动佣金")
    private BigDecimal eventCommission;

    @ApiModelProperty(value = "代理佣金")
    private BigDecimal agentCommission;
}
