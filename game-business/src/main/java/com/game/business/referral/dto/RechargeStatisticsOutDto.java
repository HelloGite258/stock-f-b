package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/11/29
 */
@Data
public class RechargeStatisticsOutDto {

    private Long id;

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "VIP等级")
    private Integer level;

    @ApiModelProperty(value = "注册时间")
    private String statisticalTime;

    @ApiModelProperty(value = "登录时间")
    private String loginTime;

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

    @ApiModelProperty(value = "直接下级数量")
    private Integer childCount;

    @ApiModelProperty(value = "投注金额")
    private BigDecimal betAmount;
}
