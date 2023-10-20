package com.game.business.registration.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RegistrationConfigurationOutDto {

    @ApiModelProperty(value = "配置键名-固定不更改")
    private String configKey;

    @ApiModelProperty(value = "是否展示")
    private Boolean displayOrNot;

    @ApiModelProperty(value = "是否必填")
    private Boolean isItMandatory;
}
