package com.game.brazil.game.dto;

import lombok.Data;

import java.util.List;

@Data
public class HomeGameViewDto {
    String name;
    String icon;
    Integer all;
    Integer now=9;
    List<GameInfoDto> gameList;
}
