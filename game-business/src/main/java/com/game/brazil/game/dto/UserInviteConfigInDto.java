package com.game.brazil.game.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserInviteConfigInDto {
    @NotNull
    private Integer id;
}
