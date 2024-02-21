package com.game.business.playerVip;

import com.YLZ.game.entity.brazil.BrazilPlayerInfo;
import com.YLZ.game.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.dto.BrazilPlayerVipInfoDto;

import java.util.List;


public interface PlayerVipService {

    BrazilPlayerVipInfo queryNextLevelInfo(BrazilPlayerInfo playerInfo);

    List<BrazilPlayerVipInfoDto> queryVipList(Long agentId);

    void getPlayerVipUpgrade(BrazilPlayerInfo player);
}
