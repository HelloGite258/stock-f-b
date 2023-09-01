package com.hash.utils.lottery;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hash.common.constant.LotteryGameConstant;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Yu
 * date 2023-05-15 11:36
 * Version 1.0
 * @ClassName LotteryGameUtil
 * @Description TODO
 */
public class LotteryGameUtil {
    /**
     * 根据开奖结果获取上一期对应的展示开奖结果
     * @param rewardResult
     * @return
     */
    public static List<Integer> getPreResult(JSONObject rewardResult){
        List<Integer> result=new ArrayList<>();
        //获取总和值的  大小、单双
        JSONArray sumArray=rewardResult.getJSONArray(LotteryGameConstant.LOTTERY_GAME_TYPE_SUM.toString());
        //龙虎
        JSONArray dtArray=rewardResult.getJSONArray(LotteryGameConstant.LOTTERY_GAME_TYPE_DT.toString());
        //特殊
        JSONArray spArray=rewardResult.getJSONArray(LotteryGameConstant.LOTTERY_GAME_TYPE_SPECIAL.toString());
        //斗牛
        JSONArray dnArray=rewardResult.getJSONArray(LotteryGameConstant.LOTTERY_GAME_TYPE_DOUNIU.toString());
        result.addAll(sumArray);
        result.addAll(dtArray);
        result.addAll(spArray);
        result.add(dnArray.getInteger(2));
        return result;
    }
}
