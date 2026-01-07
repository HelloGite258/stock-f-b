package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TakeCardAddInDto {
    @NotBlank
    private String type;

    @NotBlank
    private String typeName;

    @NotBlank
    private String name;

    @NotBlank
    private String accountNo;

}
