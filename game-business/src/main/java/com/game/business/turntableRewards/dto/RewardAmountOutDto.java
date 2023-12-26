package com.game.business.turntableRewards.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Data
public class RewardAmountOutDto {
    @ApiModelProperty(value = "奖励金额")
    private BigDecimal rewardAmount;

}
