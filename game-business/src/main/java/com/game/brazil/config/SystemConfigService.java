package com.game.brazil.config;

import com.alibaba.fastjson.JSONObject;
import com.game.brazil.config.dto.GameRtpBlackLevelDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;

public interface SystemConfigService {
    JSONObject getSystemConfig(Long agentId);
    JSONObject getSystemConfig(Long agentId,String key);

    GameRtpBlackLevelDto queryRtpBlackLevel(BrazilPlayerInfo data);
}
