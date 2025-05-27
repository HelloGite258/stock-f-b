package com.game.business.carouse;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;

import java.util.List;

public interface GameCarouseInfoService {
    List<GameCarouseInfoOutDto> gameCarouseInfoList(Long agentId);


    void registerReward(Long siteId,Long agentId,BrazilPlayerWalletInfo brazilPlayerWalletInfo,String ip);
}
