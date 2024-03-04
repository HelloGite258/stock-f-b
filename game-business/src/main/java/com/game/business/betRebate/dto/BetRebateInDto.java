package com.game.business.betRebate.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BetRebateInDto {
    @ApiModelProperty(value = "奖励等级")
    private Integer rewardLevel;
}
