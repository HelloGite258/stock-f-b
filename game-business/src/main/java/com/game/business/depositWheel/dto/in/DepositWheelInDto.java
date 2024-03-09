package com.game.business.depositWheel.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;


@Data
public class DepositWheelInDto {
    @ApiModelProperty(value = "活动类型")
    @NotNull
    private Integer activityType;
}
