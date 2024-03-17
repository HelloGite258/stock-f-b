package com.game.business.bettingOnWheels;

import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsOutDto;
import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsWinningOutDto;

public interface BettingOnWheelsService {
    BettingOnWheelsOutDto bettingOnWheelsQuery(Long agentId);

    BettingOnWheelsWinningOutDto bettingOnWheelsLottery(Long agentId);

    void bettingOnWheelsRewardCollection(Long agentId,Integer activityType);
}
