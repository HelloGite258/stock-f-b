package com.game.business.referral;

import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public interface ChangePlayerInfoService {
    Map changePlayerInfoCount(HttpServletRequest request);

    Map effectiveBetting(HttpServletRequest request,Long searchDay);

    BrazilPlayerInfo playerInfoByInfo(HttpServletRequest request);

    Long effectivePlayer(Long id);
}
