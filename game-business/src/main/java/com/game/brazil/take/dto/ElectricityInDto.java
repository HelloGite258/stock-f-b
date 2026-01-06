package com.game.brazil.take.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ElectricityInDto {
    @NotNull
    private Long id;

    @NotNull
    private Integer type;

    @NotNull
    private BigDecimal amount;
}
