package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/3
 */
@Data
public class TodayCommissionOutDto {

    @ApiModelProperty(value = "代理账号")
    private String playerId;

    @ApiModelProperty(value = "代理等级")
    private Integer playerLevel;

    @ApiModelProperty(value = "未领取佣金")
    private BigDecimal todayCommission;
}
