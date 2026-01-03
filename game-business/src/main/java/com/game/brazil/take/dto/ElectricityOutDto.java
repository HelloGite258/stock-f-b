package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ElectricityOutDto {
    private Long id;

    private Integer type;

    private Integer status;

    private BigDecimal amount;
}
