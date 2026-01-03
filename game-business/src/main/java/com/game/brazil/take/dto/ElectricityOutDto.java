package com.game.brazil.take.dto;

import lombok.Data;

@Data
public class ElectricityOutDto {
    private Long id;

    private Integer type;

    private Integer status;

    private Boolean amount;
}
