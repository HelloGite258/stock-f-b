package com.game.brazil.user.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UserPersonOutDto {
    private String email;

    private String fb;

    private String te;

    private Long user_id;

    private String ws;
}
