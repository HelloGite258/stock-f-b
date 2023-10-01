package com.game.business.registration;

import com.game.business.registration.dto.out.RegistrationConfigurationfoOutDto;
import com.game.business.registration.mapper.RegistrationConfigurationfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lw
 * @version 1.0
 * @since 2023-10-01
 */
@Service
public class RegistrationConfigurationfoServiceImpl implements RegistrationConfigurationfoService{
    @Resource
    private RegistrationConfigurationfoMapper registrationConfigurationfoMapper;
    @Override
    public List<RegistrationConfigurationfoOutDto> RegistrationConfigurationfoList() {
        return registrationConfigurationfoMapper.RegistrationConfigurationfoList();
    }
}
