package com.game.business.referral;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public interface ChangePlayerInfoService {
    Map changePlayerInfoCount(HttpServletRequest request);

    Map effectiveBetting(HttpServletRequest request,Long searchDay);
}
