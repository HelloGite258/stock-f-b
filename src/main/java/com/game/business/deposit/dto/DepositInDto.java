package com.game.business.deposit.dto;

import lombok.Data;

@Data
public class DepositInDto {

    private Integer paymentType;
    private String realName;
    private String bankCode;
    private String bankName;
    private Integer depositAmount;

}
