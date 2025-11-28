package com.game.brazil.user.dto;

import lombok.Data;

@Data
public class TakeCardDto {
    private Long id;
    private String card;
    private String email;
    private String name;
    private String phone;
    private String type;
    private Long user_id;
    private Boolean isDefault;
}
