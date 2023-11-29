package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author 13676
 * @date 2023/11/29
 */
@Data
public class RechargeStatisticsOutDto {

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "统计日期")
    private Date statisticalTime;

    @ApiModelProperty(value = "总存款")
    private BigDecimal totalRecharge;

    @ApiModelProperty(value = "存款次数")
    private BigDecimal totalOutNumber;

    @ApiModelProperty(value = "总提现")
    private BigDecimal totalWithdrawal;

    @ApiModelProperty(value = "提现次数")
    private BigDecimal totalInNumber;

    @ApiModelProperty(value = "充提差")
    private BigDecimal chargingDifference;

    @ApiModelProperty(value = "当前余额")
    private BigDecimal currentBalance;
}
