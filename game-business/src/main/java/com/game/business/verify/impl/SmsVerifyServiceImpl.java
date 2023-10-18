package com.game.business.verify.impl;

import com.YLZ.game.constants.RegisterConfigConstans;
import com.YLZ.game.constants.WebConfigConstants;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.verify.SmsVerifyService;
import com.game.business.webConfig.WebConfigService;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import com.unimtx.Uni;
import com.unimtx.UniException;
import com.unimtx.UniResponse;
import com.unimtx.model.UniMessage;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.WebsiteInformationConfiguration;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilWebsiteInformationConfigurationMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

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
                throw new ServiceException("Sending, please wait！");
            }
            //获取短信配置
            Map<String, WebConfigOutDto> map= webConfigService.webConfigList(agent.getId());
            //发送限制次数配置
            String phoneCodeLimitCacheKey=agent.getId() + ":" + phone;
            Integer sendNum=0;
            WebConfigOutDto limitConfig=map.get(WebConfigConstants.SMS_SEND_LIMIT);
            if(limitConfig!=null&&StringUtils.isNotBlank(limitConfig.getValue())){
                Integer sendLimit=Integer.valueOf(limitConfig.getValue());
                //发送限制判断
                if(redisUtil.hasKey(phoneCodeLimitCacheKey)){
                    Object phoneCodeLimitObj=redisUtil.get(phoneCodeLimitCacheKey);
                    if(phoneCodeLimitObj!=null){
                        sendNum=(Integer) phoneCodeLimitObj;
                    }
                }
                if(sendLimit>0&&sendNum>=sendLimit){
                    //发送过于频繁，请稍后再试
                    throw new ServiceException("Sent too frequently, please try again later!");
                }
            }
            WebConfigOutDto websiteInformationConfiguration_KEY_ID=map.get(RegisterConfigConstans.ACCESS_KEY_ID);
            if (websiteInformationConfiguration_KEY_ID == null || StringUtils.isBlank(websiteInformationConfiguration_KEY_ID.getValue())) {
                throw new ServiceException(RegisterConfigConstans.ACCESS_KEY_ID + " unset");
            }
            WebConfigOutDto websiteInformationConfiguration_KEY_SECRET=map.get( RegisterConfigConstans.ACCESS_KEY_SECRET);
            if (websiteInformationConfiguration_KEY_SECRET == null || StringUtils.isBlank(websiteInformationConfiguration_KEY_SECRET.getValue())) {
                throw new ServiceException(RegisterConfigConstans.ACCESS_KEY_SECRET + " unset");
            }
            try {
                //生成验证码
                String code = StringUtils.randomGen(6);
                //发送验证码
                this.sendCode(key, phone, code,min, websiteInformationConfiguration_KEY_ID.getValue(), websiteInformationConfiguration_KEY_SECRET.getValue());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                throw new ServiceException("send code error");
            }
            //手机短信验证码发送频率限制缓存
            redisUtil.set(phoneCodeLimitCacheKey,sendNum+1,300);
            return min*60;
        }catch (Exception e){
            log.error(e.getMessage(),e);
            throw new ServiceException(e.getMessage());
        }finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }


    }

    @Override
    public Boolean verifyCode(String phone, String type,String code) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        String key = type + agent.getId() + ":" + phone;
        if (!redisUtil.hasKey(key)) {
            return false;
        }
        String verificationCode = (String) redisUtil.get(key);
        if (!code.equals(verificationCode)) {
            return false;
        }
        return true;
    }

    /**
     *
     * @param key 缓存key
     * @param phone 手机号码
     * @param code 验证码
     * @param vaildTime 有效期 分钟
     * @param accessKeyId 短信验证配置 key
     * @param accessKeySecret 短信验证配置 密钥
     */
    public void sendCode(String key, String phone, String code,Integer vaildTime, String accessKeyId, String accessKeySecret) {
        Uni.init(accessKeyId, accessKeySecret);
        UniMessage message =UniMessage.build()
                .setTo(phone)
                .setSignature("欢迎使用lmygame")
                .setContent("your verification code:" + code + ". Valid within "+vaildTime+" minutes.");
        try {
            UniResponse res = message.send();
            log.info(JSONObject.toJSONString(res));
        }catch (UniException e){
            log.error(e.getMessage(),e);
            throw new ServiceException("Send sms code error!");
        }
        redisUtil.set(key, code, vaildTime*60);
    }

}
