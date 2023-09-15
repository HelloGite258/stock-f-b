package com.game.business.player.dto.out;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 16:42
 */
@Data
public class PlayerLoginOutDto {

    private String accountId;

    private String token;
    /**
     * 真金
     */
    private BigDecimal realBalance;

    /**
     * 账号状态
     */
    private Integer status;


    private String referralCode;
}
