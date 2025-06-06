package com.game.brazil.deduct;

import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;

public interface DeductConfigService {

    /**
     * 注册掉绑
     * 偷人模式判断是否掉绑
     * @param agentId
     * @param playerId
     * @return
     */
    Boolean processDeductConfigByRegister(Long agentId,Long agentWorkerId,Long playerId);

    /**
     * 注册掉绑配置同步上级
     * @param parentPlayer
     * @param playerId
     */
    void addDeductConfigByRegister(BrazilPlayerInfo parentPlayer, Long playerId);

}
