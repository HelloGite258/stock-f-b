package com.game.business.registration;

import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;
import com.game.business.registration.mapper.RegistrationConfigurationMapper;
import com.game.common.constant.CacheConstant;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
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

    @Override
    @Cacheable(value = CacheConstant.API_REGISTER_CONFIG_CACHE,key="#agentId")
    public Map<String, RegistrationConfigurationOutDto> RegistrationConfigurationList(Long agentId) {
        return new HashMap<String, RegistrationConfigurationOutDto>() {{
            registrationConfigurationMapper.RegistrationConfigurationList(agentId).forEach(x -> {
                put(x.getName(), x);
            });
        }};
    }
}
