package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderHistoryOutDto {
    //提现时间
    private String createTime;

    //提现金额
    private BigDecimal money;

    //提现订单号
    private String addOrder;

    //提现状态
    private Integer status;

    //三方单号
    private String takeOrder;

    //实际到账金额
    private BigDecimal trueMoney;

    //银行
    private String bankName;

    //账户名称
    private String name;

    //到账地址
    private String card;

    private Boolean isImage;


    //备注
    private String remark;
}
