package com.game.brazil.gglgame.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HomeGameItemDto {
    Long gameId;
    String img;
    String name;
    String title;
    String content;
    Integer type;
    BigDecimal betAmount;

    //奖品列表
    List<HomeGamePrizeItemDto> rewardList;
}
