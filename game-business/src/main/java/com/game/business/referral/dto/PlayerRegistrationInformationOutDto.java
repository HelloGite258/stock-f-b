package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author 13676
 * @date 2023/12/2
 */
@Data
public class PlayerRegistrationInformationOutDto {
    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "注册时间")
    private Date registerTime;

    @ApiModelProperty(value = "上次登录时间")
    private Date lastLoginTime;

    @ApiModelProperty(value = "角色 0.普通 1.代理 2.客服")
    private Integer playerRole;

    @ApiModelProperty(value = "是否有效玩家")
    private Boolean availFlag;

    @ApiModelProperty(value = "在线状态")
    private Boolean loginStatus;
}
