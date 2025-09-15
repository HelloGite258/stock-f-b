package com.game.brazil.game;

import java.math.BigDecimal;

public interface BuildGameLogService {

    /**
     * 指定玩家id生成 记录
     * @param playerId
     * @param amount
     */
    void buildGameLogByPlayer(Long playerId, BigDecimal amount);

}
