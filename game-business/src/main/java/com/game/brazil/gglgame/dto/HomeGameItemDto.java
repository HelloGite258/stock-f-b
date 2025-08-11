package com.game.brazil.gglgame.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HomeGameItemDto {
    Long gameId;
    String img;
    String name;
    String title;
    String content;
    Integer type;
    BigDecimal betAmount;

}
