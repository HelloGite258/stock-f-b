package com.game.brazil.gglgame.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HomeGamePrizeItemDto {
    String name;
    String img;
    BigDecimal reward;
}
