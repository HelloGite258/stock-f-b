package com.game.business.game;


import com.game.business.game.dto.*;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface GameService {

    List<GameCategoryOutDto> getGameCategoryList();

    List<GameBrandOutDto> getBrandList(Integer categoryId);

    List<GameOrBrandDtoOut> getGameList(Long agentId,Integer categoryId, Integer brandId,String cacheKey);

    String getGameLink(GetGameLinkInDto dto, HttpServletRequest request);

    List<GameBrandSelectListOutDto> queryBrandSelectList();
}
