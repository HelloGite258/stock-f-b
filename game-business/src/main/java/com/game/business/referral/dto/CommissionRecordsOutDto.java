package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author 13676
 * @date 2023/12/3
 */
@Data
public class CommissionRecordsOutDto {
    @ApiModelProperty(value = "贡献日期")
    private Date collectionTime;

    @ApiModelProperty(value = "贡献人数")
    private Integer collaboratorsNumber;

    @ApiModelProperty(value = "贡献金额")
    private BigDecimal commission;
}
