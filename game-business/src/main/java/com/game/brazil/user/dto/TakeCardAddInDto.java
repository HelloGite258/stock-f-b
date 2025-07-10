package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TakeCardAddInDto {
    @NotBlank
    private String card;

    private String email;

    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    @NotBlank
    private String type;
}
