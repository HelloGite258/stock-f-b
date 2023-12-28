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

    @ApiModelProperty(value = "奖励类型 -2:直接提现 -1:为未中奖 0:为福袋 其他数字对标奖励金额")
    private Integer rewardType;
}
