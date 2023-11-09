package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-11-09 15:12
 * Version 1.0
 * @ClassName QueryTranscationBetStatic
 * @Description TODO
 */
@Data
public class QueryTranscationBetStatic {
    @ApiModelProperty(value = "游戏日期")
    String gameDate="ALL";
    @ApiModelProperty(value = "投注总数")
    Integer betCount=0;
    @ApiModelProperty(value = "投注总金额")
    BigDecimal totalBet=BigDecimal.ZERO;
    @ApiModelProperty(value = "总输赢金额")
    BigDecimal totalWinlose=BigDecimal.ZERO;
}
