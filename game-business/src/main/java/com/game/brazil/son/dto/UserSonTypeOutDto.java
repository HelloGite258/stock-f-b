package com.game.brazil.son.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class UserSonTypeOutDto {
    //充值人数
    private Integer add_people = 0;
    //首充人数
    private Integer first_add = 0;
    //直接下级
    private Integer son_1 = 0;
    //充值金额,一级的
    private BigDecimal son1_add_money = BigDecimal.ZERO;
    //下级充值总额
    private BigDecimal son_add_money_all = BigDecimal.ZERO;
    //佣金
    private BigDecimal commission = BigDecimal.ZERO;
}
