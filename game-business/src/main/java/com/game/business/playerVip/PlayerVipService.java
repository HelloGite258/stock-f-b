package com.game.business.playerVip;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public interface PlayerVipService {
    Map playerVipLevel(HttpServletRequest request);
}
