package com.game.business.dayDeposit.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author 13676
 * @date 2023/12/24
 */
@Data
public class RechargeCommissionOutDto {
    @ApiModelProperty(value = "彩金上线")
    private BigDecimal maxRewardAmount;

    List<ParamConfigDtoListOutDto> RechargeCommissionOutDto;
}
