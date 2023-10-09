package com.game.business.deposit.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositInDto {

    private Integer paymentType;
    private String realName;
    private String bankCode;
    private String bankName;
    private BigDecimal depositAmount;

}
