package com.game.business.carouse.dailySignIn.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SignInRewardDto {

    BigDecimal betAmountLimit;
    Integer betNum;
    BigDecimal rewardMoney;
    Integer signInDay;

}
