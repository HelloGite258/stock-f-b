package com.game.business.bettingOnWheels.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BetOutDto {
    @ApiModelProperty(value = "投注局数")
    private Long betNums;

    @ApiModelProperty(value = "获得摇奖次数")
    private Long rewardsNumber;

    @ApiModelProperty(value = "活动类型")
    private Integer activityType;
}
