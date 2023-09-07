package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-05-26 15:44
 * Version 1.0
 * @ClassName QueryReferralConfigOutDto
 * @Description TODO
 */
@Data
public class QueryReferralConfigOutDto {
    Integer level;
    BigDecimal odds;
}
