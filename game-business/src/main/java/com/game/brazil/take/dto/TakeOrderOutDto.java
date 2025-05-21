package com.game.brazil.take.dto;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class TakeOrderOutDto {
    //操作类型
    private String task_name;

    private String create_time;
    //操作金额
    private BigDecimal before_take_game;
    //打码值
    private BigDecimal new_take_game;
}
