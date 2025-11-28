package com.game.brazil.take.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class TakeOrderInDto {
    @NotBlank
    private String type;

    @NotNull
    private Integer time;

    Integer accountType;
}
