package com.game.business.game.brand;

import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.game.dto.GameInfoDto;
import com.game.business.game.dto.GameBrandOutDto;
import com.game.business.game.mapper.GameAgentGameMapper;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoSwitchingEntity;
import org.jeecg.modules.system.mapper.brazil.GameInfoMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class GameBrandServiceImpl implements GameBrandService {

    @Resource
    private GameAgentGameMapper gameAgentGameMapper;

    @Resource
    private GameInfoMapper gameInfoMapper;

    @Override
    @Cacheable(value = CacheConstant.API_GAME_BRAND_LIST_CACHE, key = "#agentId", unless = "#result == null or #result.size()==0 ")
    public List<GameBrandOutDto> getBrandList(Long agentId) {
        return gameAgentGameMapper.getBrandList(agentId);
    }

    @Override
    public List<GameInfoDto> getBrBrandList(Long agentId, Integer category) {
        List<GameInfoDto> list = gameAgentGameMapper.getBrBrandList2(agentId, category);
        if (list == null || list.isEmpty()) {
            list = gameAgentGameMapper.getBrBrandList(category);
        }
        return list;
    }

    @Override
    public List<GameInfoDto> getBrBrandList(String playType, Integer category, Long agentId) {
        Integer count = gameAgentGameMapper.getBrBrandCount(agentId, category);
        if (count != null && count > 0) {
            return gameAgentGameMapper.getBrBrandTypeList2(playType, agentId);
        }
        return gameAgentGameMapper.getBrBrandTypeList(playType, category);
    }

    @Override
    public GameInfoSwitchingEntity queryGameSwitchingInfo(String gameId, Integer gameBrand, Long agentId) {
        GameInfoSwitchingEntity gameInfoSwitchingEntity = gameAgentGameMapper.queryGameSwitchingInfo2(gameId, gameBrand, agentId);
        if (gameInfoSwitchingEntity != null) {
            return gameInfoSwitchingEntity;
        }
        return gameAgentGameMapper.queryGameSwitchingInfo(gameId, gameBrand);
    }

    @Override
    public GameInfoEntity queryGameInfo(String gameId, Integer gameBrand) {
        return gameInfoMapper.selectOne(new LambdaQueryWrapper<GameInfoEntity>()
                .eq(GameInfoEntity::getGameId, gameId)
                .eq(GameInfoEntity::getGameBrand, gameBrand)
                .last(" limit 1 "));
    }

}
