package com.game.business.depositWheel;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.depositWheel.dto.in.DepositWheelInDto;
import com.game.business.depositWheel.dto.out.DepositRecordOutDto;
import com.game.business.depositWheel.dto.out.DepositWheelOutDto;
import com.game.business.depositWheel.dto.out.DepositTurntableRewardsOutDto;

import java.util.List;


public interface DepositWheelService {
    List<DepositWheelOutDto> depositWheelQuery(Long agentId);

    DepositTurntableRewardsOutDto getDepositWheelShake(Long agentId, DepositWheelInDto dto);

    IPage<DepositRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize);

    IPage<DepositRecordOutDto> getWinningRecord(Long agentId, Integer pageNo, Integer pageSize);
}
