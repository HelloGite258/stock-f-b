package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/13
 */
@Data
public class BettingStatisticsSummaryOutDto {
    @ApiModelProperty(value = "直接有效投注")
    private BigDecimal directBetting;

    @ApiModelProperty(value = "直接输赢")
    private BigDecimal directWinLose;

    @ApiModelProperty(value = "其他有效投注")
    private BigDecimal otherBetting;

    @ApiModelProperty(value = "其他输赢")
    private BigDecimal otherWinLose;

    @ApiModelProperty(value = "有效投注")
    private BigDecimal totalBetting;

    @ApiModelProperty(value = "总输赢")
    private BigDecimal totalWinLose;
}
