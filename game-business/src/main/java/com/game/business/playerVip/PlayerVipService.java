package com.game.business.playerVip;

import com.game.config.PlayerRedisEntity;
import org.jeecg.modules.system.dto.BrazilPlayerVipInfoDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import java.util.List;


public interface PlayerVipService {

    BrazilPlayerVipInfo queryNextLevelInfo(BrazilPlayerInfo playerInfo);

    List<BrazilPlayerVipInfoDto> queryVipList(Long agentId);

    void getPlayerVipUpgrade(BrazilPlayerInfo player);
}
