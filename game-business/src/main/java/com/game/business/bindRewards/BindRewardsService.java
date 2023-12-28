package com.game.business.bindRewards;

import com.game.business.bindRewards.dto.BindRewardsInDto;
import com.game.business.bindRewards.dto.BindRewardsOutDto;

/**
 * 查询、领取 绑定奖励
 * @author lw 2023-11-13
 */
public interface BindRewardsService {
    /**
     * 获取绑定奖励集合
     * @param agentId 代理ID
     * @return BindRewardsOutDto 返回绑定奖励集合
     */
    BindRewardsOutDto bindRewardsQuery(Long agentId);

    /**
     * 领取绑定奖励
     * @param bindRewardsInDto 传参绑定奖励实体类
     */
    void bindRewardsCollection(BindRewardsInDto bindRewardsInDto);

    /**
     * APP下载奖励领取
     */
    void appDownloadReward();
}
