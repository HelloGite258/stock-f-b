package com.game.business.registration;

import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;
import com.game.business.registration.mapper.RegistrationConfigurationMapper;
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
    public Map<String, RegistrationConfigurationOutDto> RegistrationConfigurationList() {
        return new HashMap<String, RegistrationConfigurationOutDto>() {{
            registrationConfigurationMapper.RegistrationConfigurationList().forEach(x -> {
                put(x.getName(), x);
            });
        }};
    }
}
