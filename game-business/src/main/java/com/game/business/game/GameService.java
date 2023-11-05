package com.game.business.game;


import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GameCategoryOutDto;
import com.game.business.game.dto.GameOrBrandDtoOut;
import com.game.business.game.dto.GetGameLinkInDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface GameService {

    List<GameCategoryOutDto> getGameCategoryList();

    List<GameOrBrandDtoOut> getGameList(Long agentId,Integer categoryId, Integer brandId,String cacheKey);

    List<GameOrBrandDtoOut> getHotGameList(Long agentId);

    String getGameLink(GetGameLinkInDto dto, HttpServletRequest request);

    List<GameBrandSelectListOutDto> queryBrandSelectList();
}
