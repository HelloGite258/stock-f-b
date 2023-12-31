package com.game.business.turntableRewards.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/28
 */
@Data
public class RewardAmountListOutDto {
    @ApiModelProperty(value = "奖励金额")
    private BigDecimal rewardAmount;

    @ApiModelProperty(value = "奖励类型 -2:直接提现 -1:为未中奖 1-4数字显示奖励金额 5-8:显示为福袋图片或文字")
    private Integer rewardType;
}
