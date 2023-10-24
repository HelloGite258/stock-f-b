package com.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class FullGameLoginDto implements Serializable {

    @ApiModelProperty(value = "游戏平台")
    @NotBlank(message = "platType is not null")
    private String platType;

    @ApiModelProperty(value = "游戏类型")
    @NotBlank(message = "gameType is not null")
    private String gameType;


    @ApiModelProperty(value = "游戏code")
    private String gameCode;


    @ApiModelProperty(value = "游戏语言")
    @NotBlank(message = "lang is not null")
    private String lang;


    @ApiModelProperty(value = "终端类型")
    @NotBlank(message = "ingress is not null")
    private String ingress;

    @ApiModelProperty(value = "返回地址，游戏退出时跳转地址")
    private String returnUrl;

    @ApiModelProperty(value = "可为空，试玩游戏传1")
    private Integer urlType;

    Integer gameBrand;//游戏品牌

    public Integer getUrlType() {
        return urlType==null?0:urlType;
    }
}

