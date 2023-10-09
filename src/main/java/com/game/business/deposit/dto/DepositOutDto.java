package com.game.business.deposit.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-10-09 10:32
 * Version 1.0
 * @ClassName DepositOutDto
 * @Description TODO
 */
@Data
public class DepositOutDto {

    //充值金额
    BigDecimal depositAmount;
    //目标所属银行
    String targetSourceBank;
    //目标所属银行账号
    String targetSourceBankAccountNum;
    //目标所属银行账号名称
    String targetSourceBankAccountName;

    Long orderTime;//订单生成日期--过期时间五分钟
}
