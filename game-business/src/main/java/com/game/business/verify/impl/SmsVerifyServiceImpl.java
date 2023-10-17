package com.game.business.verify.impl;

import com.YLZ.game.constants.RegisterConfigConstans;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.verify.SmsVerifyService;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import com.unimtx.Uni;
import com.unimtx.model.UniMessage;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.WebsiteInformationConfiguration;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilWebsiteInformationConfigurationMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class SmsVerifyServiceImpl implements SmsVerifyService {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    BrazilWebsiteInformationConfigurationMapper brazilWebsiteInformationConfigurationMapper;

    @Override
    public Integer sendCode(String phone, String type, int min) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        String key = type + agent.getId() + ":" + phone;
        if (redisUtil.hasKey(key)) {
            return Math.toIntExact(redisUtil.getExpire(key));
        }
        WebsiteInformationConfiguration websiteInformationConfiguration_KEY_ID = brazilWebsiteInformationConfigurationMapper
                .selectOne(new LambdaQueryWrapper<WebsiteInformationConfiguration>()
                        .eq(WebsiteInformationConfiguration::getName, RegisterConfigConstans.ACCESS_KEY_ID)
                        .eq(WebsiteInformationConfiguration::getAgentId, agent.getId()));
        if (websiteInformationConfiguration_KEY_ID == null || websiteInformationConfiguration_KEY_ID.getAttrValue() == null) {
            throw new ServiceException(RegisterConfigConstans.ACCESS_KEY_ID + " unset");
        }
        WebsiteInformationConfiguration websiteInformationConfiguration_KEY_SECRET = brazilWebsiteInformationConfigurationMapper
                .selectOne(new LambdaQueryWrapper<WebsiteInformationConfiguration>()
                        .eq(WebsiteInformationConfiguration::getName, RegisterConfigConstans.ACCESS_KEY_SECRET)
                        .eq(WebsiteInformationConfiguration::getAgentId, agent.getId()));
        if (websiteInformationConfiguration_KEY_SECRET == null || websiteInformationConfiguration_KEY_SECRET.getAttrValue() == null) {
            throw new ServiceException(RegisterConfigConstans.ACCESS_KEY_SECRET + " unset");
        }
        try {
            //生成验证码
            String code = StringUtils.randomGen(6);
            //发送验证码
            this.sendCode(key, phone, code,min, websiteInformationConfiguration_KEY_ID.getAttrValue(), websiteInformationConfiguration_KEY_SECRET.getAttrValue());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceException("send code error");
        }
        return min*60;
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
        UniMessage.build()
                .setTo(phone)
                .setSignature(accessKeySecret)
                .setContent("your verification code:" + code + ". Valid within "+vaildTime+" minutes.");
        redisUtil.set(key, code, vaildTime*60);
    }

}
