package com.game.business.game;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.game.dto.GameOrBrandDtoOut;
import com.game.business.game.dto.QueryAllGameInDto;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;

import java.util.List;

public interface GameListService {

    /**
     * 根据品牌获取游戏列表
     * @param brandId
     * @return
     */
    List<GameInfoEntity> gameList(Long agentId,Integer brandId);

    /**
     * 获取代理游戏列表
     * @param agentId
     * @return
     */
    List<AgentGameEntity> agentGameList(Long agentId);

    /**
     * 根据代理id查询所有游戏
     * @param agentId
     * @return
     */
    IPage<GameOrBrandDtoOut> queryGameListForAll(QueryAllGameInDto dto);


}
