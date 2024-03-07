package com.game.business.rebateConfiguration;

import com.game.business.rebateConfiguration.dto.RebateConfigurationAwardDto;


public interface RebateConfigurationService {
    RebateConfigurationAwardDto rebateConfigurationConfig(Long agentId);

    void rebateConfigurationReceive(Long agentId);
}
