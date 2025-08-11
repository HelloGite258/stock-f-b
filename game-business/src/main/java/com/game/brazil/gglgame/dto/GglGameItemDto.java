package com.game.brazil.gglgame.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GglGameItemDto {


    @ApiModelProperty(value = "图片地址")
    String img;
    @ApiModelProperty(value = "奖金")
    BigDecimal val;
    @ApiModelProperty(value = "奖品类型 1现金 2实物")
    Integer rewardType;
}
