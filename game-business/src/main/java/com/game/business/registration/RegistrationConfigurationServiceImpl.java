package com.game.business.registration;

import com.YLZ.game.constants.CacheConstant;
import com.YLZ.game.constants.WebConfigConstants;
import com.game.business.player.dto.in.RegisterPlayerInDto;
import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;
import com.game.business.registration.mapper.RegistrationConfigurationMapper;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lw
 * @version 1.0
 * @since 2023-10-01
 */
@Service
public class RegistrationConfigurationServiceImpl implements RegistrationConfigurationService {
    @Resource
    private RegistrationConfigurationMapper registrationConfigurationMapper;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;


    @Override
    @Cacheable(value = CacheConstant.API_REGISTER_CONFIG_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public Map<String, RegistrationConfigurationOutDto> RegistrationConfigurationList(Long agentId) {
        List<RegistrationConfigurationOutDto> list= registrationConfigurationMapper.RegistrationConfigurationList(agentId);
        Map<String, RegistrationConfigurationOutDto> map=new HashMap<>();
        list.forEach(item->{
            map.put(item.getConfigKey(),item);
        });
        return map;
    }

    @Override
    public void playerRegisterVaildConfig(RegisterPlayerInDto dto) {
        //获取配置项
        Map<String, RegistrationConfigurationOutDto> configMap=this.RegistrationConfigurationList(dto.getAgentId());
        if (configMap==null||configMap.size()==0){
            return;
        }
        //telegram验证
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_TELEGRAM)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_TELEGRAM);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getTelegram())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1054);
            }
        }
        //facebook验证
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_FACEBOOK)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_FACEBOOK);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getFacebook())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1054);
            }
        }
        //instagram验证
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_INSTAGRAM)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_INSTAGRAM);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getInstagram())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1054);
            }
        }
        //whatsapp验证
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_WHATSAPP)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_WHATSAPP);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getWhatsapp())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1054);
            }
        }
        //手机验证
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_MOBILE)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_MOBILE);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getPhone())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1052);
            }
        }
        //手机验证码
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_MOBILE_VERIFY)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_MOBILE_VERIFY);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getVerifyPhoneCode())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1053);
            }
        }
        //邮箱验证
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_MAIL)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_MAIL);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getEmail())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1054);
            }
        }
        //邮箱验证码
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_MAIL_VERIFY)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_MAIL_VERIFY);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getVerifiyMailCode())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1055);
            }
        }
        //真实姓名
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_REAL_NAME)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_REAL_NAME);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& StringUtils.isEmpty(dto.getRealName())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1082);
            }
        }
        //银行信息
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_BANK_INFO)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_BANK_INFO);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()
                    && (StringUtils.isEmpty(dto.getBankName())
                    || StringUtils.isEmpty(dto.getBankCode())
                    )
            ){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1056);
            }
        }
        //银行信息
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_REAL_NAME)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_REAL_NAME);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()
                    && StringUtils.isEmpty(dto.getRealName())
            ){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1082);
            }
        }
        //推荐人
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_REFERRAL_ID)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_REFERRAL_ID);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()&& dto.getReferralCode()==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1057);
            }
        }

        //注册IP限制
        if(configMap.containsKey(WebConfigConstants.REGISTER_CONFIG_IP_VERIFY)){
            RegistrationConfigurationOutDto config=configMap.get(WebConfigConstants.REGISTER_CONFIG_IP_VERIFY);
            if(config.getDisplayOrNot()&&config.getIsItMandatory()){
                if(StringUtils.isEmpty(dto.getIp())){
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1058);
                }
                //查询该ip下的注册玩家总数
                Integer count=brazilPlayerInfoMapper.queryRegisterIpCount(dto.getAgentId(), dto.getIp());
                if(count>0){
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1059);
                }
            }
        }
    }
}
