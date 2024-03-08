package com.game.business.freeSpins;

import com.game.business.freeSpins.dto.FreeSpinsOutDto;
import com.game.business.freeSpins.dto.FreeTurntableRewardsOutDto;


public interface FreeSpinsService {
    FreeSpinsOutDto freeSpinsQuery(Long agentId);

    FreeTurntableRewardsOutDto getFreeSpinsShake(Long agentId);
}
