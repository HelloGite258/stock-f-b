package com.game.business.game;


import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GameCategoryOutDto;
import com.game.business.game.dto.GameOrBrandDtoOut;
import com.game.business.game.dto.GetGameLinkInDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface GameService {

    List<GameCategoryOutDto> getGameCategoryList();

    List<GameOrBrandDtoOut> getGameList(Long agentId,Integer categoryId, Integer brandId,String cacheKey);

    List<GameOrBrandDtoOut> getHotGameList(Long agentId);

    String getGameLink(GetGameLinkInDto dto);

    List<GameBrandSelectListOutDto> queryBrandSelectList();

    /**
     * 查询游戏奖池
     * @return
     */
    BigDecimal queryGamePrizePool();

    /**
     * 首页-热门游戏、热门分类游戏列表
     * @return
     */
    Map<Integer,List<GameOrBrandDtoOut>> queryHomeHotGameList();

    void collectGame(Integer gameId);

    void delCollectGame(Integer gameId);
}
