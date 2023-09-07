package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-05-18 16:46
 * Version 1.0
 * @ClassName QueryLotteryConfigOutDto
 * @Description TODO
 */
@Data
public class QueryLotteryConfigOutDto {
    BigDecimal minBet;//最小投注
    BigDecimal maxBet;//最大投注
}
