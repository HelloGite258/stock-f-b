package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserPersonInDto {

    @NotBlank
    private String username;

    @NotBlank
    private String phone;

    @NotBlank
    private String email;
}
