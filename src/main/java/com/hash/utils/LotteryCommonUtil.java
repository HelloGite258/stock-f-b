package com.hash.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-02-21 16:32
 */
@Slf4j
public class LotteryCommonUtil {

    /**
     * 循环遍历以逗号分隔拼接成字符
     *
     * @param result
     * @return
     */
    public static String regProcessResult(Map<String, String> result) {
        String txt = "";
        for (String key : result.keySet()) {
            txt = txt + result.get(key) + ",";
        }
        //去除最后一位的逗号
        txt = txt.substring(0, txt.length() - 1);
        return txt;
    }

    /**
     * 获取指定字符串出现的次数
     *
     * @param srcText  源字符串
     * @param findText 要查找的字符串
     * @return
     */
    public static int appearNumber(String srcText, String findText) {
        int count = 0;
        Pattern p = Pattern.compile(findText);
        Matcher m = p.matcher(srcText);
        while (m.find()) {
            count++;
        }
        return count;
    }

    /**
     * 首字符大写
     *
     * @param s
     */
    public static String ucwords(String s) {
        String[] split = s.split(" ");
        String text = "";
        //按空格分隔成数组
        for (int i = 0; i < split.length; i++) {
            // .substring(0,1) 截取数组的首字母   +split[i].substring(1); 再加上后面
            String s2 = split[i].substring(0, 1).toUpperCase() + split[i].substring(1);
            text = text + " " + s2;
        }
        return text.trim();
    }
}
