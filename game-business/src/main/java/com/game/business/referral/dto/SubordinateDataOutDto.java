package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author lw
 * @date 2023-11-27
 */
@Data
public class SubordinateDataOutDto {

    @ApiModelProperty(value = "游戏名称")
    private String gameName;

    @ApiModelProperty(value = "游戏类型")
    private Integer gameType;

    @ApiModelProperty(value = "玩家总投注")
    private BigDecimal playerTotalBet;

    @ApiModelProperty(value = "在线玩家数量")
    private Integer playerLine;

    @ApiModelProperty(value = "收益级别")
    private Integer gameLevel;

    @ApiModelProperty(value = "提供收益")
    private BigDecimal playerIncome;

}
