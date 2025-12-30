package com.game.brazil.config;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.modules.system.entity.brazil.BrazilSystemConfig;
import org.jeecg.modules.system.mapper.brazil.BrazilSystemConfigMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;


@Service
public class SystemConfigServiceImpl implements SystemConfigService{
    @Resource
    BrazilSystemConfigMapper brazilSystemConfigMapper;

    @Override
    public JSONObject getSystemConfig(Long agentId) {
        BrazilSystemConfig brazilSystemConfig=brazilSystemConfigMapper.queryConfig(agentId);
        JSONObject config=brazilSystemConfig.getJsonParamsAllDetail();
        return config;
    }

    @Override
    public JSONObject getSystemConfig(Long agentId, String key) {
        BrazilSystemConfig brazilSystemConfig=brazilSystemConfigMapper.queryConfig(agentId);
        JSONObject config=brazilSystemConfig.getJsonParamsDetail(key);
        return config;
    }
}
