package com.game.business.deposit.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositInDto {

    // 支付类型 1 银行 2 虚拟货币
    private Integer paymentType;
    // 支付方式 数据库id
    private Integer payId;
    // 充值金额
    private BigDecimal depositAmount;

}
