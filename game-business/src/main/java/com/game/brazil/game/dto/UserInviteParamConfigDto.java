package com.game.brazil.game.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserInviteParamConfigDto {
    private Integer id;
    //0 未开 1 可以开 2 已经开了
    private Integer open;

    private Integer num = 1;

    private BigDecimal prize;

    private BigDecimal dm;
}
