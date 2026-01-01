package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserPersonPutInDto {
    @NotBlank(message = "密码不能为空")
    private String old_password;

    @NotBlank(message = "密码不能为空")
    private String new_password;

    @NotBlank(message = "密码不能为空")
    private String confirm_password;
}
