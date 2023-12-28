package com.game.business.dayDeposit.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/24
 */
@Data
public class ParamConfigDtoListOutDto {

    @ApiModelProperty(value = "大于等于")
    private BigDecimal depositAmountLimit;

    @ApiModelProperty(value = "奖励比例")
    private BigDecimal rewardRate;
}
