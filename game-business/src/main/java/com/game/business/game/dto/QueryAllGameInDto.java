package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QueryAllGameInDto {
    Long agentId;
    @ApiModelProperty(value = "游戏名称")
    String gameName;
    @ApiModelProperty(value = "游戏分类")
    Integer gameCategory;//游戏分类
    @ApiModelProperty(value = "游戏品牌")
    Integer gameBrand;//游戏品牌
    private Integer pageNo = 1;
    private Integer pageSize = 10;

}
