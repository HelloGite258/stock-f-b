package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Yu
 * date 2023-10-16 11:27
 * Version 1.0
 * @ClassName QueryTranscationBetLogOutDto
 * @Description TODO
 */
@Data
public class QueryTranscationBetLogOutDto {
    @ApiModelProperty(value = "游戏品牌名称")
    String gameBrandName;//游戏品牌名称
    @ApiModelProperty(value = "游戏名称")
    String gameName;//游戏名称
    @ApiModelProperty(value = "投注金额")
    BigDecimal betAmount;//投注金额
    @ApiModelProperty(value = "输赢金额")
    BigDecimal winloseAmount;//输赢金额
    @ApiModelProperty(value = "投注时间")
    Date betTime;//投注时间

    Integer gameStatus;//0:未完成、1:已完成、2:已取消、3:已撤单
}
