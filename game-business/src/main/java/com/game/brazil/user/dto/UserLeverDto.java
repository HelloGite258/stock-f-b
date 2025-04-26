package com.game.brazil.user.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 13676
 * @date 2025/4/5
 */
@Data
public class UserLeverDto {
    private BigDecimal need_game;
    private BigDecimal need_deposit;
    private BigDecimal bouns;//待领取的奖金
    private List<LeverDto> lever_list = new ArrayList<>();
    private LeverDto next_lever;
    private BigDecimal need_game_next;
    private BigDecimal need_deposit_next;
}
