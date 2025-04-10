package com.game.brazil.take.dto;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class TakeOrderOutDto {
    private String task_name;

    private String create_time;
    //之前打码量
    private BigDecimal before_take_game;
    //最新打码量
    private BigDecimal new_take_game;
}
