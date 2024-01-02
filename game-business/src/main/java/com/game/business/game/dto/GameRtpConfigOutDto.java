package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Yu
 * date 2023-12-24 23:13
 * Version 1.0
 * @ClassName GameRtpConfigOutDto
 * @Description TODO
 */
@Data
public class GameRtpConfigOutDto {
    @ApiModelProperty("头部网站标题描述")
    String headText;
    @ApiModelProperty("网站主域名")
    String domainName;
    @ApiModelProperty("背景图")
    String backImg;
    @ApiModelProperty("头部滚动公告文字")
    String headNotice;
    @ApiModelProperty("头部网站icon")
    String headWebIcon;
    @ApiModelProperty("宣传大图")
    String headPropImg;
    @ApiModelProperty("宣传大图-网站logo")
    String headPropLogo;
    @ApiModelProperty("底部版权声明文本")
    String footText;
    @ApiModelProperty("游戏合作品牌图片")
    List<String> gameBrandImgs;
}
