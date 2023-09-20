package com.game.business.game;

import com.game.business.game.mapper.AgentGameGameMapper;
import com.game.business.game.mapper.GameCategoryGameMapper;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.brazil.game.entity.AgentGameEntity;
import org.jeecg.modules.brazil.game.entity.GameCategoryEntity;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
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
    AgentGameGameMapper agentGameGameMapper;

    @Override
    public List<GameCategoryEntity> getGameCategoryList() {
//        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameCategoryGameMapper.getGameCategoryList(1L);
    }

    @Override
    public List<AgentGameEntity> getGameList(Integer categoryId) {
//        AgentInfo agent = ThreadLocalUserData.getAgent();
        return agentGameGameMapper.getAgentGameList(1L, categoryId);
    }
}
