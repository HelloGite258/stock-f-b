package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrderHistoryOutDto {
    private String create_time;

    private BigDecimal money;

    private String add_order;

    private Integer status;

    private String take_order;

    private BigDecimal true_money;

    private String card;
}
