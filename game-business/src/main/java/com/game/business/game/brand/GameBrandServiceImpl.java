package com.game.business.game.brand;

import com.YLZ.game.constants.CacheConstant;
import com.game.brazil.game.dto.GameInfoDto;
import com.game.business.game.dto.GameBrandOutDto;
import com.game.business.game.mapper.GameAgentGameMapper;
import org.jeecg.modules.system.entity.brazil.GameInfoSwitchingEntity;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class GameBrandServiceImpl implements GameBrandService {

    @Resource
    GameAgentGameMapper gameAgentGameMapper;

    @Override
    @Cacheable(value = CacheConstant.API_GAME_BRAND_LIST_CACHE, key = "#agentId", unless = "#result == null or #result.size()==0 ")
    public List<GameBrandOutDto> getBrandList(Long agentId) {
        return gameAgentGameMapper.getBrandList(agentId);
    }

    @Override
    public List<GameInfoDto> getBrBrandList(Long agentId) {
        return gameAgentGameMapper.getBrBrandList(agentId);
    }

    @Override
    public List<GameInfoDto> getBrBrandList(Long agentId, String playType) {
        return gameAgentGameMapper.getBrBrandTypeList(agentId, playType);
    }

    @Override
    public GameInfoSwitchingEntity queryGameSwitchingInfo(Long agentId, String gameId, Integer gameBrand) {
        return gameAgentGameMapper.queryGameSwitchingInfo(agentId, gameId, gameBrand);
    }

}
