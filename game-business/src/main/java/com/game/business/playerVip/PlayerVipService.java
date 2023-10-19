package com.game.business.playerVip;

import com.game.business.playerVip.dto.out.PlayerVipOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

public interface PlayerVipService {

    BrazilPlayerVipInfo queryNextLevelInfo(BrazilPlayerInfo playerInfo);

    List<BrazilPlayerVipInfo> queryVipList(Long agentId);

}
