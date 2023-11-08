package com.game.business.carouse.dailySignIn.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class SignInRewardParamDto {

    Integer betNum;

    List<SignInReward> paramList = new ArrayList<>();

    @Data
    public static class SignInReward {

        BigDecimal rewardMoney;
        BigDecimal betAmountLimit;
        Integer signInDay;
    }

}
