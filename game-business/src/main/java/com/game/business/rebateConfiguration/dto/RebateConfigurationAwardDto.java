package com.game.business.rebateConfiguration.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class RebateConfigurationAwardDto {
    @ApiModelProperty(value = "返奖金额")
    private BigDecimal rewardMoney = BigDecimal.ZERO;

    @ApiModelProperty(value = "昨日投注金额")
    private BigDecimal betAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "大分类名称列")
    private List<String> categoryName = new ArrayList<>();

    @ApiModelProperty(value = "数据行")
    private List<RebateConfigurationDto> rebateConfigurationDto = new ArrayList<>();

}
