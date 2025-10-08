package com.game.brazil.config;

import com.alibaba.fastjson.JSONObject;
import com.game.brazil.config.dto.GameRtpBlackLevelDto;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilSystemConfig;
import org.jeecg.modules.system.entity.brazil.BrazilUserBindPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilSystemConfigMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilUserBindPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAgentInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Service
public class SystemConfigServiceImpl implements SystemConfigService{
    @Resource
    BrazilSystemConfigMapper brazilSystemConfigMapper;
    @Resource
    BrazilUserBindPlayerInfoMapper brazilUserBindPlayerInfoMapper;
    @Resource
    BrazilAgentInfoMapper brazilAgentInfoMapper;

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

    @Override
    public GameRtpBlackLevelDto queryRtpBlackLevel(BrazilPlayerInfo data) {
        GameRtpBlackLevelDto dto = new GameRtpBlackLevelDto();

        if (data.getWorkerId() != null) {
            BrazilUserBindPlayerInfo workerInfo = brazilUserBindPlayerInfoMapper.selectById(data.getWorkerId());
            if (workerInfo != null) {
                dto.setRtpLevel(workerInfo.getRtpLevel());
                dto.setBlackLevel(workerInfo.getBlackLevel());
            }
        }

        AgentInfo agentInfo = brazilAgentInfoMapper.selectById(data.getAgentId());
        if (agentInfo != null) {
            if (agentInfo.getRtpLevel() != null && (dto.getRtpLevel() == null || dto.getRtpLevel().compareTo(new BigDecimal(-1))==0)) {
                dto.setRtpLevel(agentInfo.getRtpLevel());
            }
            if (agentInfo.getBlackLevel() != null && (dto.getBlackLevel() == null || dto.getBlackLevel() == 0)) {
                dto.setBlackLevel(agentInfo.getBlackLevel());
            }
        }

        return dto;
    }
}
