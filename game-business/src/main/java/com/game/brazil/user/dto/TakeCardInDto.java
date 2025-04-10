package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TakeCardInDto {
    @NotBlank
    private String take_password;
}
