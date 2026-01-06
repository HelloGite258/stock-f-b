package com.game.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Slf4j
public class HmacSha256Util {

    public static String secretKey="Zj8Fb0YxQ2aT5wL9pJ4hS7dV1gC6kE8uM2nR3qT0vB5yX7zD1H8pJ6mK4tW2sV9aE0fG1zH3yK6uM";

    public static String hmacSha256Base64ByData(Object data,Long timeStamp) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes("UTF-8"), "HmacSHA256");
            mac.init(secretKeySpec);
            String text=data.toString()+"&"+timeStamp;
            byte[] rawHmac = mac.doFinal(text.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256 Base64 计算失败", e);
        }
    }
    public static String hmacSha256Base64ByUser(Object data,String userSign) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes("UTF-8"), "HmacSHA256");
            mac.init(secretKeySpec);
            String text=data.toString()+"&"+userSign;
            byte[] rawHmac = mac.doFinal(text.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256 Base64 计算失败", e);
        }
    }
    public static boolean verifyHmacSha256Base64ByData(Object data,Long timestamp, String sign) {
        try {
            String signature = hmacSha256Base64ByData(data,timestamp);
            return signature.equals(sign);
        }catch (Exception e){
            log.error("加密失败");
            log.error(e.getMessage(),e);
        }
        return false;
    }
    public static boolean verifyHmacSha256Base64ByUser(Object data,String userSign, String sign) {
        try {
            String signature = hmacSha256Base64ByUser(data,userSign);
            return signature.equals(sign);
        }catch (Exception e){
            log.error("加密失败");
            log.error(e.getMessage(),e);
        }
        return false;
    }
}
