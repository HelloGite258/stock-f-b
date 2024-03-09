package com.game.business.freeSpins;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.freeSpins.dto.FreeRecordOutDto;
import com.game.business.freeSpins.dto.FreeSpinsOutDto;
import com.game.business.freeSpins.dto.FreeTurntableRewardsOutDto;


public interface FreeSpinsService {
    FreeSpinsOutDto freeSpinsQuery(Long agentId);

    FreeTurntableRewardsOutDto getFreeSpinsShake(Long agentId);

    IPage<FreeRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize);

    IPage<FreeRecordOutDto> getWinningRecord(Long agentId, Integer pageNo, Integer pageSize);
}
