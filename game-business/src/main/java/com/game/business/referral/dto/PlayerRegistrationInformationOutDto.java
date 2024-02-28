package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author 13676
 * @date 2023/12/2
 */
@Data
public class PlayerRegistrationInformationOutDto {
    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "VIP等级")
    private Integer level;

    @ApiModelProperty(value = "注册时间")
    private String registerTime;

    @ApiModelProperty(value = "状态")
    private Boolean playerStatus;

    @ApiModelProperty(value = "上次登录时间")
    private String lastLoginTime;

    @ApiModelProperty(value = "登录次数")
    private Integer lastLoginNumber;

    @ApiModelProperty(value = "角色 0.普通 1.代理 2.客服")
    private Integer playerRole;

    @ApiModelProperty(value = "初始存款")
    private Boolean availFlag;

    @ApiModelProperty(value = "在线状态")
    private Boolean loginStatus;
}
