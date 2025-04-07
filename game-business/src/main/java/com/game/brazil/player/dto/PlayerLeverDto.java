package com.game.brazil.player.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 13676
 * @date 2025/4/5
 */
@Data
public class PlayerLeverDto {
    private BigDecimal need_game;
    private List<LeverDto> lever_list = new ArrayList<>();
    private LeverDto next_lever;
}
