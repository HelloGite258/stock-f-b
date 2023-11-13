package com.game.business.dayDeposit.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author lw
 */
@Data
public class DayDepositInDto {
    /**
     * 代理ID
     */
    private Long agentId;

    /**
     * 充值金额
     */
    BigDecimal depositAmountLimit;
}
