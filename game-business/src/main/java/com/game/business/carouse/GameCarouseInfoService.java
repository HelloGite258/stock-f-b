package com.game.business.carouse;

import com.YLZ.game.entity.brazil.BrazilPlayerWalletInfo;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;


import java.util.List;

public interface GameCarouseInfoService {
    List<GameCarouseInfoOutDto> gameCarouseInfoList(Long agentId);

    void registerReward(Long agentId, BrazilPlayerWalletInfo brazilPlayerWalletInfo, String ip);
}
