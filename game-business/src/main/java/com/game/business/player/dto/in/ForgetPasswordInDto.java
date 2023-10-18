package com.game.business.player.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author Yu
 * date 2023-10-18 15:22
 * Version 1.0
 * @ClassName ForgetPasswordInDto
 * @Description TODO
 */
@Data
public class ForgetPasswordInDto {
    @ApiModelProperty(value = "玩家账号")
    @NotBlank
    String playerAccount;
    @ApiModelProperty(value = "发送类型 1手机号 2邮箱")
    @NotNull
    Integer sendType;
    @ApiModelProperty(value = "发送地址")
    @NotBlank
    String sendAddress;
    @ApiModelProperty(value = "验证码")
    @NotBlank
    String verifyCode;
    @ApiModelProperty(value = "修改密码")
    @NotBlank
    String password;
}
