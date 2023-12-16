package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/15
 */
@Data
public class ContributingUsersOutDtoSummary {
    @ApiModelProperty(value = "直接下级")
    private Integer directSubordinates;

    @ApiModelProperty(value = "其他下级")
    private Integer otherSubordinates;

    @ApiModelProperty(value = "直接下级投注")
    private BigDecimal directSubordinatesBetting;

    @ApiModelProperty(value = "其他下级投注")
    private BigDecimal otherSubordinatesBetting;

    @ApiModelProperty(value = "直接下级贡献")
    private BigDecimal directSubordinatesContribution;

    @ApiModelProperty(value = "其他下级贡献")
    private BigDecimal otherSubordinatesContribution;

}
