package com.game.brazil.player.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2025/4/6
 */
@Data
public class LeverDto {
    private Long id;
    private Integer vip_lever;
    private BigDecimal need_game;
    private BigDecimal week_send;
    private BigDecimal month_send;
}
