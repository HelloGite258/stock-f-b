package com.game.business.turntableRewards.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author 13676
 * @date 2024/1/2
 */
@Data
public class LotteryRecordOutDto {

    @ApiModelProperty(value = "摇奖时间")
    private LocalDateTime lotteryTime;

    @ApiModelProperty(value = "中奖金额")
    private BigDecimal requiredAmount;

    @ApiModelProperty(value = "i.摇奖 2.提现")
    private Integer lotteryType;
}
