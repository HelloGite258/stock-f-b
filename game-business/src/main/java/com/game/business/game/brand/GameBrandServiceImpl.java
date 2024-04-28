package com.game.business.game.brand;

import com.YLZ.game.constants.CacheConstant;
import com.game.business.game.dto.GameBrandOutDto;
import com.game.business.game.mapper.GameAgentGameMapper;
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

}
