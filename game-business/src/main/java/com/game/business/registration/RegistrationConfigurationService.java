package com.game.business.registration;

import com.game.business.player.dto.in.RegisterPlayerInDto;
import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;

import java.util.List;
import java.util.Map;

public interface RegistrationConfigurationService {
    Map<String, RegistrationConfigurationOutDto> RegistrationConfigurationList(Long agentId);

    void playerRegisterVaildConfig(RegisterPlayerInDto dto);
}
