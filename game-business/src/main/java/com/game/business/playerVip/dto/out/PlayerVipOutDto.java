package com.game.business.playerVip.dto.out;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PlayerVipOutDto {
    /**
     * VIP下一等级成长值
     */
    private BigDecimal levelUpDepositAmount;
    /**
     * 百分比
     */
    private BigDecimal percentageMoney;
    /**
     * 等级
     */
    private Integer vipLevel;
    /**
     * 玩家实际成长值
     */
    private BigDecimal bettingRecordMoney;
    /**
     * VIP等级集合
     */
    private List<PlayerVipInfoOutDto> playerVipInfoOutDtos;
}
