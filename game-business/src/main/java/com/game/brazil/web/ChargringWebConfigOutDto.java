package com.game.brazil.web;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChargringWebConfigOutDto {

    // 费率
    private BigDecimal withdrawRate = BigDecimal.ZERO;

    // 最低提现金额
    private BigDecimal minAmount = BigDecimal.ZERO;

    // 客服链接
    private String customer = "";

}
