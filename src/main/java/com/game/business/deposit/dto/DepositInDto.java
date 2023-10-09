package com.game.business.deposit.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositInDto {

    //支付类型
    private Integer paymentType;
    //玩家银行信息-持卡人姓名
    private String realName;
    //玩家银行信息-银行卡号
    private String bankCode;
    //玩家银行信息-银行名
    private String bankName;
    //充值金额
    private BigDecimal depositAmount;

}
