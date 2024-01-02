package com.game.business.turntableRewards;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.turntableRewards.dto.LotteryRecordOutDto;
import com.game.business.turntableRewards.dto.RewardAmountOutDto;
import com.game.business.turntableRewards.dto.TurntableRewardsOutDto;

/**
 * @author 13676
 * @date 2023/12/26
 */
public interface TurntableRewardsService {
    RewardAmountOutDto getTurntableActivityRewardAmount();

    TurntableRewardsOutDto getShakeNumber();

    TurntableRewardsOutDto getShake();

    void getWithdrawal();

    IPage<LotteryRecordOutDto> getLotteryRecord(Integer pageNo, Integer pageSize);
}
