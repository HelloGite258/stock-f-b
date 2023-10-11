package com.game.business.game;

import com.game.business.game.mapper.GameAgentGameMapper;
import com.game.business.game.mapper.GameCategoryGameMapper;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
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
    public List<AgentGameEntity> getGameList(Integer categoryId) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameAgentGameMapper.getAgentGameList(agent.getId(), categoryId);
    }
}
