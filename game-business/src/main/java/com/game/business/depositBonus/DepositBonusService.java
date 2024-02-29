package com.game.business.depositBonus;

import com.game.business.depositBonus.dto.DepositBonusOutDto;

import java.util.List;

public interface DepositBonusService {
    List<DepositBonusOutDto> depositBonusQuery(Long agentId);

    void depositBonusReceive(Long agentId);
}
