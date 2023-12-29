package com.game.business.turntableRewards;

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
}
