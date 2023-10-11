package com.game.business.game;


import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;

import java.util.List;

public interface GameService {

    List<GameCategoryEntity> getGameCategoryList();

    List<AgentGameEntity> getGameList(Integer categoryId);
}
