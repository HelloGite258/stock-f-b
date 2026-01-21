package com.game.brazil.web;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChargringWebConfigOutDto {

    // 费率
    private BigDecimal withdrawRate = BigDecimal.ZERO;

    // 最低提现金额
    private BigDecimal minAmount = BigDecimal.ZERO;

    // 最高提现金额
    private BigDecimal maxAmount = BigDecimal.ZERO;

    // 最高提现金额
    private Integer withdrawNum = 0;

    // 提现开始时间
    private String startTime;

    // 提现结束时间
    private String endTime;

    // 客服链接
    private String customer = "";

}
