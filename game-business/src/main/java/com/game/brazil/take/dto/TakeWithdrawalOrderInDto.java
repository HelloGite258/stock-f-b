package com.game.brazil.take.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class TakeWithdrawalOrderInDto {

    @NotNull
    private BigDecimal take_money;

    @NotBlank
    private String take_password;

    private Integer take_type;//0普通提款 1 虚拟货币提款
}
