package com.game.brazil.user.dto;

import lombok.Data;

@Data
public class TakeUsdtCardDto {
    private Long id;
    private String wallet;
    private String remark;
    private String type;
    private Boolean isDefault;
    private Long user_id;
}
