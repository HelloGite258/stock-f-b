package com.game.business.withdrawal.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawalInDto {

    private Integer withdrawalType;

    private BigDecimal withdrawalAmount;

    private String payId;

}
