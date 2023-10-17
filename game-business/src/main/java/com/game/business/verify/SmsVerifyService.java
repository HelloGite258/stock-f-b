package com.game.business.verify;

public interface SmsVerifyService {
    /**
     * 根据手机号发送验证码
     * @param phone 发送手机号
     * @param type 发送类型
     * @param min 有效分钟数
     * @return 有效时间 s/秒
     */
    Integer sendCode(String phone,String type,int min);

    /**
     * 校验验证码
     * @param phone 发送手机号
     * @param type 发送类型
     * @param code 验证码
     * @return
     */
    Boolean verifyCode(String phone,String type,String code);

}
