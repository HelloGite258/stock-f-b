package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderOutDto {
    private List<OrderHistoryOutDto> data_list = new ArrayList();

    private BigDecimal total_add = BigDecimal.ZERO;

    private BigDecimal take_total = BigDecimal.ZERO;
}
