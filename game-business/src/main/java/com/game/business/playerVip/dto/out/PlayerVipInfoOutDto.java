package com.game.business.playerVip.dto.out;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PlayerVipInfoOutDto {

    private Integer vipLevel;

    private BigDecimal levelUpDepositAmount;

    private BigDecimal levelUpWaterAmount;

    private BigDecimal rewardAmount;

    private BigDecimal commission;

    private BigDecimal bettingRebate;

}
