package com.game.business.rebateConfiguration.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
public class RebateConfigurationDto {

    @ApiModelProperty(value = "VIP等级列")
    private Integer vipLevel;

    @ApiModelProperty(value = "返利倍率行(百分比%)")
    private List<BigDecimal> referralOdds;

}
