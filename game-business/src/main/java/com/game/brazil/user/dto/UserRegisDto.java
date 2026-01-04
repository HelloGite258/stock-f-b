package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserRegisDto {
    //手机号
    @NotBlank
    private String mobile;
    //用户名
    @NotBlank
    private String user_name;
    //密码
    @NotBlank
    private String password;
    //密码2
    @NotBlank
    private String password2;
    //代理邀请码
    private String inviteCode;
    //上级邀请码
    private Long father1;
}
