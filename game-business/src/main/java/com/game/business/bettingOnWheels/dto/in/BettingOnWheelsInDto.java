package com.game.business.bettingOnWheels.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BettingOnWheelsInDto {
    @NotNull
    @ApiModelProperty(value = "活动类型")
    private Integer activityType;
}
