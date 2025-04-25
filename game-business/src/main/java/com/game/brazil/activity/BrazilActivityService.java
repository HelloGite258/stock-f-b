package com.game.brazil.activity;

import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;

public interface BrazilActivityService {
    /**
     * 首存奖励发放
     * @param transcationLogInfo
     */
    void firstDepositReward(BrazilTranscationLogInfo transcationLogInfo);

    /**
     * 代理玩家-下级首充奖励发放
     * @param transcationLogInfo
     */
    void agentDepositReward(BrazilTranscationLogInfo transcationLogInfo);

}
