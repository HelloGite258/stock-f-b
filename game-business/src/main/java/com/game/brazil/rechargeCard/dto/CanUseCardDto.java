package com.game.brazil.rechargeCard.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CanUseCardDto {
    String cardNo;
    String cardPwd;
    BigDecimal price;
}
