package com.game.business.transaction.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransactionOutDto {
    /**
     * 订单编码
     */
    private String orderCode;
    /**
     * 金额
     */
    private BigDecimal operateAmount;
    /**
     * 到账虚拟金额
     */
    private BigDecimal arrivedVirtualAmounts;
    /**
     * 虚拟币金额
     */
    private BigDecimal lessMoney;
    /**
     * 操作所属银行
     */
    private String operateSourceBank;
    /**
     * 操作所属银行账号
     */
    private String operateSourceBankAccountNum;
    /**
     * 操作所属银行真实名字
     */
    private String operateSourceBankAccountName;
    /**
     * 目标所属银行
     */
    private String targetSourceBank;
    /**
     * 目标所属银行账号
     */
    private String targetSourceBankAccountNum;
    /**
     * 目标所属银行真实名字
     */
    private String targetSourceBankAccountName;
    /**
     * 订单状态
     */
    private Integer status;
    /**
     * 订单生成日期--过期时间五分钟
     */
    private Long orderTime;
    /**
     * 订单类型
     */
    private Integer orderType;
    /**
     * 货币类型
     */
    private String currencyCode;
    /**
     * 虚拟币金额
     */
    private BigDecimal virtualAmount;
    /**
     * 玩家虚拟地址
     */
    private String operateVirtualAddress;
    /**
     * 到账虚拟地址
     */
    private String virtualAddress;
    /**
     * 虚拟地址二维码
     */
    private String virtualImg;
}
