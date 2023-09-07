package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-05-26 19:26
 * Version 1.0
 * @ClassName QueryReferralAmountDetailOutDto
 * @Description TODO
 */
@Data
public class QueryReferralAmountDetailOutDto {
    BigDecimal waitAmount;//待领取
    BigDecimal receiveAmount;//已领取

}
