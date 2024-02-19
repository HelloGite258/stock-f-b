package com.game.business.turntableRewards.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Data
public class TurntableRewards {

    private Long id;

    @ApiModelProperty(value = "玩家ID")
    private Long playerId;

    @ApiModelProperty(value = "代理ID")
    private Long agentId;

    @ApiModelProperty(value = "玩家账号")
    private String playerAccount;

    @ApiModelProperty(value = "代理账号")
    private String agentAccount;

    @ApiModelProperty(value = "目标金额")
    private BigDecimal rewardMoney;

    @ApiModelProperty(value = "摇奖次数")
    private Integer orderNumber;

    @ApiModelProperty(value = "中奖金额")
    private BigDecimal winningAmount;

    @ApiModelProperty(value = "目标金额")
    private BigDecimal rewardAmount;

    @ApiModelProperty(value = "打码倍数")
    private BigDecimal betAmountLimit;

    @ApiModelProperty(value = "已摇奖次数")
    private Integer stopOrderNumber;

    @ApiModelProperty(value = "需达标次数")
    private Integer mumNumber;

    @ApiModelProperty(value = "达标状态")
    private Boolean complianceStatus;

    @ApiModelProperty(value = "提现状态")
    private Boolean withdrawalStatus;

    @ApiModelProperty(value = "邀请时效")
    private Integer invitationTimeLimit;

    @ApiModelProperty(value = "提现时效")
    private Integer withdrawalTimeLimit;

    @ApiModelProperty(value = "摇奖期数")
    private String lotteryDate;
}
