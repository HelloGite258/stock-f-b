package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author lw
 * @date 2023-11-27
 */
@Data
public class LowerLevelTotalDataOutDto {
    @ApiModelProperty("邀请玩家总数")
    Integer changePlayerInfoCount = 0;

    @ApiModelProperty("直属下级")
    Integer effectivePlayerCount = 0;

    @ApiModelProperty("其他下级")
    Integer carouseInvalidCount = 0;

    @ApiModelProperty(value = "总收益")
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @ApiModelProperty(value = "下级收益")
    private BigDecimal  lowerLevelBenefits= BigDecimal.ZERO;

    @ApiModelProperty(value = "其他收益")
    private BigDecimal otherIncome = BigDecimal.ZERO;
}
