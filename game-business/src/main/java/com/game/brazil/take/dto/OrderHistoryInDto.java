package com.game.brazil.take.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderHistoryInDto {
    @NotNull
    private Long id;
}
