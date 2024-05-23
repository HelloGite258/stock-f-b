package com.game.business.bettingOnWheels;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsOutDto;
import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsWinningOutDto;
import com.game.business.freeSpins.dto.FreeRecordOutDto;

public interface BettingOnWheelsService {
    BettingOnWheelsOutDto bettingOnWheelsQuery(Long agentId);

    BettingOnWheelsWinningOutDto bettingOnWheelsLottery(Long agentId);

    void bettingOnWheelsRewardCollection(Long agentId,Integer activityType);

    IPage<FreeRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize);

    IPage<FreeRecordOutDto> getWinningRecord(Long agentId, Integer pageNo, Integer pageSize);
}
