package com.game.brazil.gglgame.service;


import com.game.brazil.gglgame.dto.GglGamePlayOutDto;
import com.game.brazil.gglgame.dto.HomeGameItemDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface GglGameService {

    List<HomeGameItemDto> queryHomeGameList();

    /**
     *
     * @param gameId 对应的游戏id 下标
     * @param request
     * @return
     */
    GglGamePlayOutDto playGglGmae(Integer gameId, HttpServletRequest request);

}
