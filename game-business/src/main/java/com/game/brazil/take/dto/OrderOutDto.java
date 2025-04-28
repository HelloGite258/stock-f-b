package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderOutDto {
    private List<OrderHistoryOutDto> list = new ArrayList();

    //总存款
    private BigDecimal total_add = BigDecimal.ZERO;

    //总提款
    private BigDecimal take_total = BigDecimal.ZERO;

    //总收益
    private BigDecimal take_profit = BigDecimal.ZERO;
}
