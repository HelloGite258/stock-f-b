package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/15
 */
@Data
public class BettingStatisticsDetailsOutDto {
    @ApiModelProperty(value = "玩家账号")
    private String playerAccount;

    @ApiModelProperty(value = "VIP等级")
    private Integer level;

    @ApiModelProperty(value = "投注时间")
    private String statisticalTime;

    @ApiModelProperty(value = "游戏品牌")
    private String gameBrand;

    @ApiModelProperty(value = "游戏类型")
    private String gameType;

    @ApiModelProperty(value = "具体游戏")
    private String specificGames;

    @ApiModelProperty(value = "投注金额")
    private BigDecimal bettingAmount;

    @ApiModelProperty(value = "输赢")
    private BigDecimal winLose;
}
