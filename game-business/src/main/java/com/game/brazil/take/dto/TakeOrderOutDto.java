package com.game.brazil.take.dto;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class TakeOrderOutDto {
    //操作类型
    private String task_name;
    //操作时间
    private String create_time;
    //操作金额
    private BigDecimal before_take_game;
    //赠送金额
    private BigDecimal giveaway_Amount;
    //打码值
    private BigDecimal new_take_game;
}
