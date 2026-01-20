package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ElectricityDto {
    private Long id;

    private Integer type;

    private Integer status;

    private String area;

    private BigDecimal amount;

    private Boolean isFreeze;
}
