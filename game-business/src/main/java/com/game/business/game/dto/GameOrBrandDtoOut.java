package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GameOrBrandDtoOut {

    //private Integer id;
    @ApiModelProperty(value = "游戏名称")
    private String name;

    @ApiModelProperty(value = "游戏编码")
    private String gameCode;

    @ApiModelProperty(value = "图片")
    private String image;

    @ApiModelProperty(value = "类型")
    private Integer type;

    @ApiModelProperty(value = "游戏数据id")
    private Integer gameRealId;

    @ApiModelProperty(value = "游戏第三方标识id")
    private Integer gameId;

    @ApiModelProperty(value = "游戏品牌")
    private Integer gameBrand;

}
