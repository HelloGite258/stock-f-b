package com.hash.utils;

import com.hash.err.ServiceException;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-02-14 14:36
 */
public class CommonAuthUtil {

    //彩票开奖交互加密密钥
    public static final String LOTTERY_PROCESS_RESULT_SECRET = "pa1^bC@bZJ^!%UmEkt,7";

    //有效时间 5分钟
    public static final Long COMMON_VAILD_TIME = 300L * 1000;

    public static String buildSign(String bodyStr) {
        String sign = SHA(bodyStr, "SHA-512");
        return sign;
    }

    public static void vaildSign(String bodyStr, HttpServletRequest request) {
        String sign = request.getHeader("sign");
        if (StringUtils.isBlank(sign)) {
            //密文不能为空
            throw new ServiceException("Ciphertext cannot be empty！");
        }
        String timestamp = request.getHeader("timestamp");
        if (StringUtils.isBlank(timestamp)) {
            //时间戳不能为空
            throw new ServiceException("Timestamp cannot be empty！");
        }
        //时间有效校验
        Long systime = new Date().getTime();
        Long reqTime = new Long(timestamp);
        Long vaildTime = systime - reqTime;
        if (!(vaildTime >= 0 && vaildTime < COMMON_VAILD_TIME)) {
            //时间校验不通过
            throw new ServiceException("Time verification failed！");
        }
        //生成签名比对
        String mysign = buildSign(bodyStr + LOTTERY_PROCESS_RESULT_SECRET + timestamp);
        if (!mysign.equals(sign)) {
            //密文无效
            throw new ServiceException("Invalid ciphertext!");
        }
    }


    /**
     * 字符串 SHA 加密
     *
     * @param strText
     * @param strType
     * @return
     */
    private static String SHA(final String strText, final String strType) {
        // 返回值
        String strResult = null;
        // 是否是有效字符串
        if (strText != null && strText.length() > 0) {
            try {
                // SHA 加密开始
                // 创建加密对象 并傳入加密類型
                MessageDigest messageDigest = MessageDigest.getInstance(strType);
                // 传入要加密的字符串
                messageDigest.update(strText.getBytes());
                // 得到 byte 類型结果
                byte byteBuffer[] = messageDigest.digest();

                // 將 byte 轉換爲 string
                StringBuffer strHexString = new StringBuffer();
                // 遍歷 byte buffer
                for (int i = 0; i < byteBuffer.length; i++) {
                    String hex = Integer.toHexString(0xff & byteBuffer[i]);
                    if (hex.length() == 1) {
                        strHexString.append('0');
                    }
                    strHexString.append(hex);
                }
                // 得到返回結果
                strResult = strHexString.toString();
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
            }
        }

        return strResult;
    }


}
