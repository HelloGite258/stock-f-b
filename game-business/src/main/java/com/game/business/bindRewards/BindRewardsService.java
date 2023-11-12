package com.game.business.bindRewards;

import com.game.business.bindRewards.dto.BindRewardsInDto;
import com.game.business.bindRewards.dto.BindRewardsOutDto;

import java.util.List;

public interface BindRewardsService {
    List<BindRewardsOutDto> bindRewardsQuery(Long agentId);

    void bindRewardsCollection(BindRewardsInDto bindRewardsInDto);
}
