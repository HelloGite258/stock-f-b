package com.game.business.game;

import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;

import java.util.List;

public interface GameListService {

    List<GameInfoEntity> gameList(Integer brandId);

    List<AgentGameEntity> agentGameList(Long agentId);


}
