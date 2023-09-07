package com.game.business.dto.out;

import lombok.Data;

import java.util.List;

/**
 * @author Yu
 * date 2023-05-24 13:50
 * Version 1.0
 * @ClassName QueryLotteryHistoryListOutDto
 * @Description TODO
 */
@Data
public class QueryLotteryHistoryListOutDto {
    String batchno;//期数
    String blockHash;//区块hash
    String rewardNums;//开奖数字
    List<String> resultNums;//开奖数字集合

}
