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
        Long workerId=data.getWorkerId();
        Long agentId=data.getAgentId();
        GameRtpBlackLevelDto dto=new GameRtpBlackLevelDto();
        if(workerId!=null){
            BrazilUserBindPlayerInfo workerInfo=brazilUserBindPlayerInfoMapper.selectById(workerId);
            if(workerInfo!=null){
                dto=new GameRtpBlackLevelDto();
                if(workerInfo.getRtpLevel()!=null){
                    dto.setRtpLevel(workerInfo.getRtpLevel());
                }
                if(workerInfo.getBlackLevel()!=null){
                    dto.setBlackLevel(workerInfo.getBlackLevel());
                }
            }
        }else if (agentId!=null){
            AgentInfo agentInfo=brazilAgentInfoMapper.selectById(agentId);
            if(agentInfo!=null){
                dto=new GameRtpBlackLevelDto();
                if(agentInfo.getRtpLevel()!=null){
                    dto.setRtpLevel(agentInfo.getRtpLevel());
                }
                if(agentInfo.getBlackLevel()!=null){
                    dto.setBlackLevel(agentInfo.getBlackLevel());
                }
            }
        }

        return dto;
    }
}
