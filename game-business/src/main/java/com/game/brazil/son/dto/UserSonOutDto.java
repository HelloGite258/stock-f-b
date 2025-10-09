package com.game.brazil.son.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class UserSonOutDto {
    // 一级总佣金
    private BigDecimal commission = BigDecimal.ZERO;

    // 二级总佣金
    private BigDecimal commission2 = BigDecimal.ZERO;

    private Integer effective_son = 0;

    private Integer effective_son2 = 0;

    //直接下属
    private Integer son = 0;
    //直接下属充值人数
    private Integer sonDeposit = 0;

    //二级下属
    private Integer son2 = 0;

    //一级充值金额
    private BigDecimal son_add = BigDecimal.ZERO;

    //二级充值金额
    private BigDecimal son2_add = BigDecimal.ZERO;


    //一级总充值
    private BigDecimal son_add_money = BigDecimal.ZERO;

    //二级总充值
    private BigDecimal son2_add_money = BigDecimal.ZERO;


    private BigDecimal son2_frist_add_money = BigDecimal.ZERO;

    private BigDecimal son2_game_all = BigDecimal.ZERO;


    private BigDecimal son_frist_add_money = BigDecimal.ZERO;

    private BigDecimal son_game_all = BigDecimal.ZERO;

    private Long user_id;
    //待领取的佣金
    private BigDecimal no_get_reward = BigDecimal.ZERO;
}
