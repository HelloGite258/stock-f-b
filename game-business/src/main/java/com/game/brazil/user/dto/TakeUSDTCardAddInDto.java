package com.game.brazil.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TakeUSDTCardAddInDto {
    @NotBlank
    private String type;

    @NotBlank
    private String accountNo;

}
