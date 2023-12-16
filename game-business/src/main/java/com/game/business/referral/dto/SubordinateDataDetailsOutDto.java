package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/15
 */
@Data
public class SubordinateDataDetailsOutDto {
    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "上级玩家")
    private String parentPlayerAccount;

    @ApiModelProperty(value = "玩家总投注")
    private BigDecimal playerTotalBet;

    @ApiModelProperty(value = "提供收益")
    private BigDecimal playerIncome;
}
