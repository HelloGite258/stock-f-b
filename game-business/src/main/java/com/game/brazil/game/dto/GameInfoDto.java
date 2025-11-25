package com.game.brazil.game.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class GameInfoDto {
    @NotNull
    private Integer id;

    @NotBlank
    private String game_code;

    @NotBlank
    private String game_code2;

    private Integer game_type;

    private String image;

    private Integer weigh;
    //是否热门
    private Boolean isHot;

    private String name;
    //是否维护
    private Boolean isMaintain;

    private String lang = "en";
}
