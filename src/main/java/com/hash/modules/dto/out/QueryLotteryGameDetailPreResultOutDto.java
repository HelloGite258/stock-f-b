package com.hash.modules.dto.out;

import com.alibaba.fastjson.JSONObject;
import com.gj.util.annotation.remark.Remark;
import lombok.Data;

import java.util.List;

/**
 * @author Yu
 * date 2023-05-12 14:18
 * Version 1.0
 * @ClassName QueryLotteryGameDetailPreResultOutDto
 * @Description TODO
 */
@Data
public class QueryLotteryGameDetailPreResultOutDto {
    @Remark("游戏期数")
    String batchNo;
    @Remark("开奖hash")
    String blockHash;
    @Remark("游戏开奖号码")
    List<Integer> rewardNums;
    @Remark("开奖结果json")
    List<Integer> rewardResult;
    @Remark("游戏状态")
    Integer gameStatus;
}
