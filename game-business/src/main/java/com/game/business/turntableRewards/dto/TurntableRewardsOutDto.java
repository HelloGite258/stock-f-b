package com.game.business.turntableRewards.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Data
public class TurntableRewardsOutDto {

    @ApiModelProperty(value = "摇奖次数")
    private Integer orderNumber = 0;

    @ApiModelProperty(value = "当前奖励金额")
    private BigDecimal winningAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "提现要求金额")
    private BigDecimal rewardAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "中奖金额")
    private BigDecimal requiredAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "奖励类型")
    private Integer rewardType = -1;

}
