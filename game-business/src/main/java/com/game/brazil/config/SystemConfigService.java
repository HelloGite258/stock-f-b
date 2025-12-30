package com.game.brazil.config;

import com.alibaba.fastjson.JSONObject;
public interface SystemConfigService {
    JSONObject getSystemConfig(Long agentId);

    JSONObject getSystemConfig(Long agentId, String key);
}
