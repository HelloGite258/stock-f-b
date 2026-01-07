package com.game.brazil.user.dto;

import lombok.Data;

@Data
public class TakeCardDto {
    private Long id;
    private String type;
    private String name;
    private String accountNo;
    private Long user_id;
    private Boolean isImage;
    private Boolean isDefault;
}
