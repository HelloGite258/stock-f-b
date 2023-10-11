package com.game.business.deposit.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositOutDto {
    // 订单编码
    String orderCode;
    // 充值金额
    BigDecimal depositAmount;
    // 目标所属银行
    String targetSourceBank;
    // 目标所属银行账号
    String targetSourceBankAccountNum;
    // 目标所属银行账号名称
    String targetSourceBankAccountName;
    // 订单状态
    Integer status;
    // 订单生成日期--过期时间五分钟
    Long orderTime;
    // 订单类型
    Integer orderType;
    // 货币类型
    String currencyCode;
    // 虚拟币金额
    BigDecimal virtualAmount;
    // 虚拟地址
    String virtualAddress;
    // 虚拟地址二维码
    String virtualImg;
}
