package com.game.business.referral.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserSonDto {
    private BigDecimal operateAmount;

    private BigDecimal todayAmount;
}
