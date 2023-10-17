package com.game.business.registration.mapper;

import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;

import java.util.List;

public interface RegistrationConfigurationMapper {
    List<RegistrationConfigurationOutDto> RegistrationConfigurationList(Long agentId);
}
