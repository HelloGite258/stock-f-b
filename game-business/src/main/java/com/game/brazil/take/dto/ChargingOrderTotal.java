package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChargingOrderTotal {
    //累计充电
    private BigDecimal battery;
    //累计金额
    private BigDecimal amount;
    //待下发
    private BigDecimal pendingAmount;
    //冻结金额
    private BigDecimal frozenAmount;
}
