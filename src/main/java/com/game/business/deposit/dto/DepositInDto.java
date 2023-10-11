package com.game.business.deposit.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositInDto {

    // 支付类型 1 银行 2 虚拟货币
    private Integer paymentType;
    // 玩家银行信息-持卡人姓名
    private String realName;
    // 玩家银行信息-银行卡号
    private String bankCode;
    // 玩家银行信息-银行名
    private String bankName;

    // 充值金额
    private BigDecimal depositAmount;

    // 虚拟货币地址
    private String virtualAddress;
    // 兑换比例
    private String exchangeRate;
    // 兑换手续费
    private String exchangeFee;

}
