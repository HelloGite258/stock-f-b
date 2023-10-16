package com.game.business.game;


import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GameOrBrandDtoOut;
import com.game.business.game.dto.GetGameLinkInDto;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;

import java.util.List;

public interface GameService {

    List<GameCategoryEntity> getGameCategoryList();

    List<GameOrBrandDtoOut> getBrandList(Integer categoryId);

    List<GameOrBrandDtoOut> getGameList(Integer categoryId, Integer brandId);

    String getGameLink(GetGameLinkInDto dto);

    List<GameBrandSelectListOutDto> queryBrandSelectList();
}
