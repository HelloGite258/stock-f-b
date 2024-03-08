package com.game.business.depositWheel;


import com.game.business.depositWheel.dto.DepositWheelOutDto;
import com.game.business.depositWheel.dto.DepositTurntableRewardsOutDto;


public interface DepositWheelService {
    DepositWheelOutDto depositWheelQuery(Long agentId);

    DepositTurntableRewardsOutDto getDepositWheelShake(Long agentId);
}
