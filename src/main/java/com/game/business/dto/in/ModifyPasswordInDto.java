package com.game.business.dto.in;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ModifyPasswordInDto {
    @NotBlank
    String oldPassword;//旧密码
    @NotBlank
    String newPassword;//新密码
    @NotBlank
    String confirmPassword;//确认密码
}
