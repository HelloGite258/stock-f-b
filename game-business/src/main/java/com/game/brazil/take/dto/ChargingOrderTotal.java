package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChargingOrderTotal {
    private BigDecimal battery;
    private BigDecimal amount;
}
