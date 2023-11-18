package com.game.business.verify.impl;

import com.YLZ.game.constants.RegisterConfigConstans;
import com.YLZ.game.constants.WebConfigConstants;
import com.alibaba.fastjson.JSONObject;
import com.game.business.verify.SmsVerifyService;
import com.game.business.webConfig.WebConfigService;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import com.unimtx.Uni;
import com.unimtx.UniException;
import com.unimtx.UniResponse;
import com.unimtx.model.UniMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.codec.binary.Base64;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilWebsiteInformationConfigurationMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class SmsVerifyServiceImpl implements SmsVerifyService {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    BrazilWebsiteInformationConfigurationMapper brazilWebsiteInformationConfigurationMapper;

    @Resource
    WebConfigService webConfigService;

    @Override
    public Integer sendCode(String phone, String type, int min) {
        //获取代理
        AgentInfo agent = ThreadLocalUserData.getAgent();
        //判断是否已发送
        String key = type + agent.getId() + ":" + phone;
/*        if (redisUtil.hasKey(key)) {
            return Math.toIntExact(redisUtil.getExpire(key));
        }*/
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:SMS:" + key;
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1060);
            }
            //获取短信配置
            Map<String, WebConfigOutDto> map = webConfigService.webConfigList(agent.getId());
            //发送限制次数配置
            String phoneCodeLimitCacheKey = agent.getId() + ":" + phone;
            int sendNum = 0;
            WebConfigOutDto limitConfig = map.get(WebConfigConstants.SMS_SEND_LIMIT);
            if (limitConfig != null && StringUtils.isNotBlank(limitConfig.getValue())) {
                int sendLimit = Integer.parseInt(limitConfig.getValue());
                //发送限制判断
                if (redisUtil.hasKey(phoneCodeLimitCacheKey)) {
                    Object phoneCodeLimitObj = redisUtil.get(phoneCodeLimitCacheKey);
                    if (phoneCodeLimitObj != null) {
                        sendNum = (Integer) phoneCodeLimitObj;
                    }
                }
                if (sendLimit > 0 && sendNum >= sendLimit) {
                    //发送过于频繁，请稍后再试
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1061);
                }
            }
            WebConfigOutDto websiteInformationConfiguration_KEY_ID = map.get(RegisterConfigConstans.ACCESS_KEY_ID);
            if (websiteInformationConfiguration_KEY_ID == null || StringUtils.isBlank(websiteInformationConfiguration_KEY_ID.getValue())) {
                throw new ServiceException(RegisterConfigConstans.ACCESS_KEY_ID + " unset");
            }
            WebConfigOutDto websiteInformationConfiguration_KEY_SECRET = map.get(RegisterConfigConstans.ACCESS_KEY_SECRET);
            if (websiteInformationConfiguration_KEY_SECRET == null || StringUtils.isBlank(websiteInformationConfiguration_KEY_SECRET.getValue())) {
                throw new ServiceException(RegisterConfigConstans.ACCESS_KEY_SECRET + " unset");
            }
            try {
                //生成验证码
                String code = StringUtils.randomGenNum(6);
                //发送验证码
                this.sendCode(key, phone, code, min, websiteInformationConfiguration_KEY_ID.getValue(), websiteInformationConfiguration_KEY_SECRET.getValue());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1062);
            }
            //手机短信验证码发送频率限制缓存
            redisUtil.set(phoneCodeLimitCacheKey, sendNum + 1, 300);
            return min * 60;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceException(e.getMessage());
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }

    @Override
    public Boolean verifyCode(String phone, String type, String code) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        String key = type + agent.getId() + ":" + phone;
        if (!redisUtil.hasKey(key)) {
            return false;
        }
        String verificationCode = (String) redisUtil.get(key);
        return code.equals(verificationCode);
    }

    /**
     * @param key             缓存key
     * @param phone           手机号码
     * @param code            验证码
     * @param vaildTime       有效期 分钟
     * @param accessKeyId     短信验证配置 key
     * @param accessKeySecret 短信验证配置 密钥
     */
    public void sendCode(String key, String phone, String code, Integer vaildTime, String accessKeyId, String accessKeySecret) throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeyException {
        Uni.init(accessKeyId, accessKeySecret);
        String sign = buildSignSms(accessKeyId, accessKeySecret);
        Map<String, String> map = new HashMap<>();
        map.put("code", code);
        map.put("ttl", vaildTime.toString());
        UniMessage message = UniMessage.build()
                .setTo(phone)
                .setSignature("Lmybet Verify")
                .setTemplateId("pub_otp_basic_en")
                .setTemplateData(map)
                .setContent("your verification code:" + code + ". Valid within " + vaildTime + " minutes.");
        try {
            UniResponse res = message.send();
            log.info(JSONObject.toJSONString(res));
        } catch (UniException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1063);
        }
        redisUtil.set(key, code, vaildTime * 60);
    }

    private String buildSignSms(String accessKeyId, String accessKeySecret) throws UnsupportedEncodingException, InvalidKeyException, NoSuchAlgorithmException {
        String randomStr = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 15);
        String buildStr = String.format("accessKeyId=%s&action=sms.message.send&algorithm=hmac-sha256&nonce=%s&timestamp=%s", accessKeyId, randomStr, new Date().getTime());
        //加密方式
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(accessKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secretKey);
        byte[] hash = sha256_HMAC.doFinal(buildStr.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeBase64String(hash);
    }

}
