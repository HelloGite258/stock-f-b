package com.game.business.exchange;

import com.game.business.exchange.dto.in.ExchangeInDto;

/**
 * @author lw
 * @date 2023-11-20
 */
public interface ExchangeService {

    /**
     * 礼包码兑换
     *
     * @param exchangeInDto 礼包码实体类
     */
    void exchangeCode(ExchangeInDto exchangeInDto, Long agentId);

}
