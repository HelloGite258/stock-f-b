package com.game.brazil.user.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserInfoDto {

    private String create_time;

    private Integer lever;

    private BigDecimal money;

    private Integer type;
}
