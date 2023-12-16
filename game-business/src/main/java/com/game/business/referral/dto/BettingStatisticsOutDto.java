package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/11/29
 */
@Data
public class BettingStatisticsOutDto {

    @ApiModelProperty(value = "玩家ID")
    private Long playerId;

    @ApiModelProperty(value = "玩家账号")
    private String playerAccount;

    @ApiModelProperty(value = "VIP等级")
    private Integer level;

    @ApiModelProperty(value = "统计开始日期")
    private String statisticalTime;

    @ApiModelProperty(value = "统计结束日期")
    private String statisticalEndTime;

    @ApiModelProperty(value = "有效投注")
    private BigDecimal effectiveBetting;

    @ApiModelProperty(value = "投注数量")
    private BigDecimal bettingNum;

    @ApiModelProperty(value = "输赢")
    private BigDecimal winLose;
}
