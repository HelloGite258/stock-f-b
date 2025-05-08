package com.game.brazil.game.dto;

import lombok.Data;

@Data
public class GiftOutDto {
    private Long id;
    private String image;
    private String title;
    private String url;
    private int weigh;
    private Boolean isHot;
}
