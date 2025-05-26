package com.game.brazil.deduct;

public interface DepositCommissionConfigService {

    /**
     * 查询上级的充值配置
     * @param parentId
     */
    void depositCommissionConfig(Long parentId,Long playerId);

}
