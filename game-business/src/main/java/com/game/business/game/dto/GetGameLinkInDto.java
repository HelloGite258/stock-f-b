package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Yu
 * date 2023-10-14 23:53
 * Version 1.0
 */
@Data
public class GetGameLinkInDto {
    @ApiModelProperty(value = "游戏第三方标识id")
    String gameId;
    @ApiModelProperty(value = "游戏品牌名称")
    String gameBrandName;
    @ApiModelProperty(value = "游戏品牌")
    Integer gameBrand;
    @ApiModelProperty(value = "游戏分类")
    Integer gameCategory;
    @ApiModelProperty(value = "游戏编码")
    String gameCode;

    @ApiModelProperty(value = "语言")
    String language;

    @ApiModelProperty(value = "1:电脑网页版、2:手机网页版")
    String ingress;

    @ApiModelProperty(value = "返回地址，游戏退出时跳转地址")
    String returnUrl;

    @ApiModelProperty(value = "是否试玩-默认否")
    Boolean isTrial;

    @ApiModelProperty(value = "彩票游戏的期数")
    String gamePeriode;

    public Boolean getTrial() {
        return isTrial==null?false:isTrial;
    }
}
