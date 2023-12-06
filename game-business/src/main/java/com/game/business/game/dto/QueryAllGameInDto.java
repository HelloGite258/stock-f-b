package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class QueryAllGameInDto {
    Long agentId;
    @ApiModelProperty(value = "游戏名称")
    String gameName;
    @ApiModelProperty(value = "游戏分类")
    Integer gameCategory;//游戏分类
    @ApiModelProperty(value = "游戏品牌")
    Integer gameBrand;//游戏品牌
    Boolean isHot;
    private Integer pageNo = 1;
    private Integer pageSize = 10;

    public String getGameName() {
        return StringUtils.isBlank(gameName)?"":gameName;
    }
}
