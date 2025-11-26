package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class UserRegisDto {
    //货币类型
    @NotBlank
    private String county;
    //父级id
    @NotNull
    private Long father1;
    //业务员id
    private Long workerId;
    //密码
    @NotBlank
    private String password;
    //密码2
    @NotBlank
    private String password2;
    //手机号

    private String phone;
    //真实名称
    private String true_name;
    //用户名
    @NotBlank
    private String user_name;
    //代理邀请码
    private String inviteCode;
    //货币符号
    private String currencyCode;
    //手机区号
    private String mobileCode;
}
