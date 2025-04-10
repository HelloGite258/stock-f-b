package com.game.brazil.son.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class UserSonOutDto {
    private BigDecimal commission = BigDecimal.ZERO;

    private BigDecimal commission2 = BigDecimal.ZERO;

    private Integer effective_son = 0;

    private Integer effective_son2 = 0;

    private Integer son = 0;

    private Integer son2 = 0;

    private Integer son2_add = 0;

    private BigDecimal son2_add_money = BigDecimal.ZERO;

    private BigDecimal son2_frist_add_money = BigDecimal.ZERO;

    private BigDecimal son2_game_all = BigDecimal.ZERO;

    private Integer son_add = 0;

    private BigDecimal son_add_money = BigDecimal.ZERO;

    private BigDecimal son_frist_add_money = BigDecimal.ZERO;

    private BigDecimal son_game_all = BigDecimal.ZERO;

    private Long user_id;
}
