package com.game.brazil.game.dto;

import lombok.Data;

@Data
public class GameInfoDto {
    private Integer id;
    private String game_code;
    private String game_code2;
    private Integer game_type;
    private String image;
    private Long weigh;
}
