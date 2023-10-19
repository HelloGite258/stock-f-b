package com.game.business.carouse;

import com.YLZ.game.constants.CacheConstant;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Service
public class GameCarouseInfoServiceImpl implements GameCarouseInfoService {

    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Resource
    private GameCarouseInfoMapper gameCarouseInfoMapper;

    @Override
    @Cacheable(value = CacheConstant.API_WEB_CAROUSE_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public List<GameCarouseInfoOutDto> gameCarouseInfoList(Long agentId) {
        List<GameCarouseInfoOutDto> gameCarouseInfoOutDtoList = gameCarouseInfoMapper.gameCarouseInfoList(agentId);
        return gameCarouseInfoOutDtoList;
    }

}
