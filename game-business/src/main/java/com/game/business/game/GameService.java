package com.game.business.game;


import com.game.business.game.dto.*;
import org.jeecg.modules.system.dto.GameRtpGameInfoOutDto;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface GameService {

    List<GameCategoryOutDto> getGameCategoryList();

    List<GameCategoryOutDto> getHomeGameCatetroyAndBrand();

    List<GameOrBrandDtoOut> getGameList(Long agentId,Integer categoryId, Integer brandId,String cacheKey);

    List<GameOrBrandDtoOut> getHotGameList(Long agentId);

    /**
     * 游戏搜索
     * @param gameName
     * @return
     */
    //List<GameOrBrandDtoOut> searchGameList(String gameName);

    /**
     * 获取游戏游玩地址
     * @param dto
     * @param request
     * @return
     */
    String getGameLink(GetGameLinkInDto dto, HttpServletRequest request);

    List<GameBrandSelectListOutDto> queryBrandSelectList();

    /**
     * 查询游戏奖池
     * @return
     */
    QueryGamePrizePoolOutDto queryGamePrizePool();

    /**
     * 首页-热门游戏、热门分类游戏列表
     * @return
     */
    Map<Integer,List<GameOrBrandDtoOut>> queryHomeHotGameList();


    /**
     * 首页-热门游戏、热门分类游戏列表
     * 有序
     * @return
     */
    List<GameHomeHotGameOutDto> queryHomeHotGameList2();

    /**
     * 查询网站rtp配置信息
     * @param agentId
     * @return
     */
    GameRtpConfigOutDto queryGameRtpConfig(Long agentId);

    /**
     * 查询rtp游戏列表信息
     * @param agentId
     * @return
     */
    List<GameRtpGameInfoOutDto> queryRtpGameList(Long agentId);

}
