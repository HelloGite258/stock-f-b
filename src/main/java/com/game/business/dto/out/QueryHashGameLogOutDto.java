package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-05-22 16:10
 * Version 1.0
 * @ClassName QueryHashGameLogOutDto
 * @Description TODO
 */
@Data
public class QueryHashGameLogOutDto {
    String betTime;//投注时间
    String gameType;//游戏类型
    String blockHash;//转账hash-即开奖结果
    BigDecimal winloseAmount;//派彩金额-投注金额=输赢金额结果
}
