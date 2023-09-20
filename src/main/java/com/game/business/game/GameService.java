package com.game.business.game;

import org.jeecg.modules.brazil.game.entity.AgentGameEntity;
import org.jeecg.modules.brazil.game.entity.GameCategoryEntity;

import java.util.List;

public interface GameService {

    List<GameCategoryEntity> getGameCategoryList();

    List<AgentGameEntity> getGameList(Integer categoryId);
}
