package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChargingOrderOutDto {
    private BigDecimal power;

    private BigDecimal orderAmount;

    private Integer chargingCycles;
}
