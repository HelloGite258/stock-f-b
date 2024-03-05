package com.game.business.betRebate;

import com.game.business.betRebate.dto.BetRebateInDto;
import com.game.business.betRebate.dto.BetRebateOutDto;

import java.util.List;

public interface BetRebateService {
    List<BetRebateOutDto> betRebateQuery(Long agentId);

    void betRebateReceive(BetRebateInDto betRebateInDto, Long agentId);
}
