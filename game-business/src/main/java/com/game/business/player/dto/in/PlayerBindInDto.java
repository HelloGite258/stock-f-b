package com.game.business.player.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PlayerBindInDto {

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "头像")
    private String portraitIndex;

    @ApiModelProperty(value = "Telegram")
    private String telegram;

    @ApiModelProperty(value = "Facebook")
    private String facebook;

    @ApiModelProperty(value = "WhatsApp")
    private String whatsApp;

    @ApiModelProperty(value = "Instagram")
    private String instagram;
}
