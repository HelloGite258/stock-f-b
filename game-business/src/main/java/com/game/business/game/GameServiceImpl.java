package com.game.business.game;

import com.game.business.game.dto.GameOrBrandDtoOut;
import com.game.business.game.mapper.GameAgentGameMapper;
import com.game.business.game.mapper.GameCategoryGameMapper;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zsh
 */
@Service
public class GameServiceImpl implements GameService {

    @Resource
    GameCategoryGameMapper gameCategoryGameMapper;

    @Resource
    GameAgentGameMapper gameAgentGameMapper;

    @Override
    public List<GameCategoryEntity> getGameCategoryList() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameCategoryGameMapper.getGameCategoryList(agent.getId());
    }

    @Override
    public List<GameOrBrandDtoOut> getBrandList(Integer categoryId) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameAgentGameMapper.getBrandList(agent.getId(), categoryId);
    }

    @Override
    public List<GameOrBrandDtoOut> getGameList(Integer categoryId, Integer brandId) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameAgentGameMapper.getAgentGameList(agent.getId(), categoryId, brandId);
    }
}
