package com.game.utils;

import com.game.err.EadException;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EAD {

    public static String getEadCode() {
        //定义密钥，36个字母和数字
        String key = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        List<String> keySplit = Arrays.asList(key.split(""));
        StringBuilder newKey = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            int number = (int) (Math.random() * keySplit.size());
            newKey.append(keySplit.get(number));
            keySplit.remove(number);
        }
        return newKey.toString();
    }

    public static String encrypt(String key, String str) throws ScriptException {
        try {
            int st = key.length();  // 获取密钥的长度
            String[] a = key.split("");  // 把密钥字符串转换为字符数组
            StringBuilder s = new StringBuilder();
            int b, b1, b2, b3;  // 定义临时变量
            for (int i = 0; i < str.length(); i++) {  // 遍历字符串
                b = str.charAt(i);  // 逐个提取每个字符，并获取Unicode编码值
                b1 = b % st;  // 求Unicode编码值得余数
                b = (b - b1) / st;  // 求最大倍数
                b2 = b % st;  // 求最大倍数的于是
                b = (b - b2) / st;  // 求最大倍数
                b3 = b % st;  // 求最大倍数的余数
                s.append(a[b3]).append(a[b2]).append(a[b1]);  // 根据余数值映射到密钥中对应下标位置的字符
            }
            return s.toString();
        } catch (Exception e) {
            throw new EadException();
        }
    }

    public static String decrypt(String data) throws ScriptException {
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("js");
        String key = data.substring(0, 36);
        String str = data.substring(36);
        int st = key.length();  // 获取密钥的长度
        int b1, b2, b3, d = 0;  // 定义临时变量
        Object b;
        List<String> s = new ArrayList<>();  // 计算加密字符串包含的字符数，并定义数组
        for (int i = 0; i < str.length() / 3; i++) {  // 以数组的长度循环次数，遍历加密字符串
            b1 = key.indexOf(str.charAt(d));  // 截取周期内第一个字符串，计算在密钥中的下标值
            d++;
            b2 = key.indexOf(str.charAt(d));  // 截取周期内第二个字符串，计算在密钥中的下标值
            d++;
            b3 = key.indexOf(str.charAt(d));  // 截取周期内第三个字符串，计算在密钥中的下标值
            d++;
            s.add(i, String.valueOf(b1 * st * st + b2 * st + b3));  // 利用下标值，反推被加密字符的Unicode编码值
        }

        b = engine.eval("String.fromCharCode(" + String.join(",", s) + ")");
        // 用fromCharCode()
        // 算出字符串
        return String.valueOf(b);  //返回被解密的字符串
    }

}
