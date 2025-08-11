package com.game.brazil.gglgame.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GglGamePlayOutDto {

    @ApiModelProperty(value = "结果集")
    List<GglGameItemDto> resultImg;

    @ApiModelProperty(value = "中奖下标")
    List<Integer> winReuslt;

    @ApiModelProperty(value = "免费游戏下标")
    Integer[] freeReuslt;


    @ApiModelProperty(value = "是否赢")
    Boolean isWin;
    @ApiModelProperty(value = "赢取金额")
    BigDecimal winAmount;
    @ApiModelProperty(value = "免费次数")
    Integer freeNum;
    @ApiModelProperty(value = "余额")
    BigDecimal balance;
}
