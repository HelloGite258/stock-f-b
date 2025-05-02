package com.game.brazil.deduct;

public interface DeductConfigService {

    /**
     * 注册掉绑
     * 偷人模式判断是否掉绑
     * @param agentId
     * @param playerId
     * @return
     */
    Boolean processDeductConfigByRegister(Long agentId,Long agentWorkerId,Long playerId);

}
