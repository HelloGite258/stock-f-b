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
public class BettingStatisticsOutDto {

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "统计日期")
    private Date statisticalTime;
    @ApiModelProperty(value = "有效投注")
    private BigDecimal effectiveBetting;

    @ApiModelProperty(value = "投注数量")
    private BigDecimal bettingNum;

    @ApiModelProperty(value = "输赢")
    private BigDecimal winLose;
}
