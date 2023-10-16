package com.game.business.playerVip;

import com.game.business.playerVip.dto.out.PlayerVipOutDto;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public interface PlayerVipService {
    PlayerVipOutDto playerVipLevel(HttpServletRequest request);
}
