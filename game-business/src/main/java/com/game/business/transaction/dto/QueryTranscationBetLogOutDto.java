package com.game.business.transaction.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Yu
 * date 2023-10-16 11:27
 * Version 1.0
 * @ClassName QueryTranscationBetLogOutDto
 * @Description TODO
 */
@Data
public class QueryTranscationBetLogOutDto {
    String gameBrandName;//游戏品牌名称
    String gameName;//游戏名称
    BigDecimal betAmount;//投注金额
    BigDecimal winloseAmount;//输赢金额
    Date betTime;//投注时间
}
