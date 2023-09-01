package com.hash.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Yu
 * @since  2023-02-17 14:21
 * @version  1.0
 */
@Slf4j
public class NumberUtil {
    private static List<List<Integer>> res = new ArrayList<>();

    //声明一个布尔数组，用来判断某个索引位置的数字是否被使用过了
    private static boolean[] used;


    public static Boolean intersection(List<String> betResult, List<String> winResult) {
        for (String win : winResult) {
            for (String bet : betResult) {
                if(bet.equals(win)){
                    return true;
                }
            }
        }
        return false;
    }

    public static List<String> permute(String resStr){
        Integer[] numbers=new Integer[resStr.length()];
        for(int i=0;i<resStr.length();i++){
            numbers[i]=Integer.parseInt(resStr.substring(i,i+1));
        }
        res=new ArrayList<>();
        List<List<Integer>> list=buildPermute(numbers);
        List<String> results=new ArrayList<>();
        for (List<Integer> integers : list) {
            String result="";
            for (Integer integer : integers) {
                result+=integer;
            }
            results.add(result);
        }
        results = results.stream().distinct().collect(Collectors.toList());
        return results;
    }

    public static List<List<Integer>> buildPermute(Integer[] nums) {
        if (nums.length == 0) {
            return res;
        }

        used = new boolean[nums.length];
        List<Integer> preList = new ArrayList<>();
        generatePermutation(nums, 0, preList);

        return res;

    }

    /**
     * 回溯
     * @param nums 给定数组
     * @param index 当前考察的索引位置
     * @param preList 先前排列好的子序列
     */
    private static void generatePermutation(Integer[] nums,int index,List<Integer> preList) {
        //index 等于给定数组的长度时，说明一种排列已经形成，直接将其加入成员变量 res 里
        if (index == nums.length) {
            //这里需要注意java的值传递
            //此处必须使用重新创建对象的形式，否则 res 列表中存放的都是同一个引用
            res.add(new ArrayList<>(preList));
            return;
        }

        for(int i = 0; i < nums.length ;i++) {
            if (!used[i]) {
                preList.add(nums[i]);
                used[i] = true;
                generatePermutation(nums, index + 1, preList);
                //一定要记得回溯状态
                preList.remove(preList.size() - 1);
                used[i] = false;
            }
        }
        return;
    }
}
