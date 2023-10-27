package com.game.business.transfer.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-10-27 15:50
 * Version 1.0
 * @ClassName TransferInDto
 * @Description TODO
 */
@Data
public class TransferInDto {
    @NotNull
    Integer brandId;
    @NotNull
    BigDecimal transferAmount;
}
