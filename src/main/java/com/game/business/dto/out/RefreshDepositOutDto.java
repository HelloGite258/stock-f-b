package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-04-06 22:08
 * Version 1.0
 * @ClassName RefreshDepositOutDto
 * @Description TODO
 */
@Data
public class RefreshDepositOutDto {
    BigDecimal realAmount;
    BigDecimal activityAmount;
}
