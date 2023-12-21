package com.game.business.referral.dto;

/**
 * @author 13676
 * @date 2023/12/19
 */

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProportionalCommitteeOutDto {

    @ApiModelProperty(value = "序号")
    private Integer serialNumber;

    @ApiModelProperty(value = "品牌名称")
    private String brandName;

    @ApiModelProperty(value = "一级返利")
    private BigDecimal firstLevelRebate;

    @ApiModelProperty(value = "二级返利 ")
    private BigDecimal secondLevelRebate;

    @ApiModelProperty(value = "三级返利 ")
    private BigDecimal thirdLevelRebate;
}
