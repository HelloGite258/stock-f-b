package com.game.business.dto.in;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-04-06 23:02
 * Version 1.0
 * @ClassName PlayerWithdrawInDto
 * @Description TODO
 */
@Data
public class PlayerWithdrawInDto {
    @NotBlank
    String toAddress;
    @NotNull
    BigDecimal amount;
    @NotBlank
    String withdrawPassword;
}
