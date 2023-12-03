package com.game.business.game.dto;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class QueryGamePrizePoolOutDto {
    @ApiModelProperty(value = "热门游戏图片")
    List<String> gameImgs;
    @ApiModelProperty(value = "奖池金额")
    BigDecimal prizePool;
}
