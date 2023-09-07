package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Yu
 * date 2023-05-19 13:35
 * Version 1.0
 * @ClassName QueryLotterGameLogOutDto
 * @Description TODO
 */
@Data
public class QueryLotterGameLogOutDto {
    String betTime;//投注时间
    String batchno;//投注期号
    Integer walletType;//下注钱包类型
    BigDecimal betAmount;//投注金额
    BigDecimal winloseAmount;//派彩金额-投注金额=输赢金额
    String betResults;//投注集合
    String winResults;//开奖数字
    String blockHash;//开奖hash
    List<String> rewardNums;////开奖数字list
}
