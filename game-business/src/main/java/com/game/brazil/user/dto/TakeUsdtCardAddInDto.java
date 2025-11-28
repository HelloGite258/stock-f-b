package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TakeUsdtCardAddInDto {
    @NotBlank
    private String wallet;

    private String remark;
    @NotBlank
    private String type;
}
