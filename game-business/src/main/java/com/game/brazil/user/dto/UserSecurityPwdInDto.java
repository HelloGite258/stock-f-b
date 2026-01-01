package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserSecurityPwdInDto {
    private String old_password;
    @NotBlank
    private String take_password;
}
