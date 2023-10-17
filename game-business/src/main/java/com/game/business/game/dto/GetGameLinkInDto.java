package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Yu
 * date 2023-10-14 23:53
 * Version 1.0
 * @ClassName GetGameLinkInDto
 * @Description TODO
 */
@Data
public class GetGameLinkInDto {
    @ApiModelProperty(value = "游戏第三方标识id")
    Integer gameId;
    @ApiModelProperty(value = "游戏品牌")
    Integer gameBrand;
    @ApiModelProperty(value = "游戏编码")
    String gameCode;

    @ApiModelProperty(value = "语言")
    String language;
}
