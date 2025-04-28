package com.game.brazil.son.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserSonBonusListOutDto {
    Long sonId;
    String rewardTime;
    BigDecimal reward;
    Integer rewardType;
    //0待领取 1已领取 2作废
    Integer status;
}
