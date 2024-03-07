package com.game.business.turntableRewards;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.turntableRewards.dto.LotteryRecordOutDto;
import com.game.business.turntableRewards.dto.RewardAmountOutDto;
import com.game.business.turntableRewards.dto.TurntableRewardsOutDto;
import com.game.business.turntableRewards.dto.WinningRecordOutDto;

/**
 * @author 13676
 * @date 2023/12/26
 */
public interface TurntableRewardsService {
    RewardAmountOutDto getTurntableActivityRewardAmount(Long agentId);

    TurntableRewardsOutDto getShakeNumber(Long agentId);

    TurntableRewardsOutDto getShake();

    void getWithdrawal();

    IPage<LotteryRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize);

    IPage<WinningRecordOutDto> getWinningRecord(Long id, Integer pageNo, Integer pageSize);
}
