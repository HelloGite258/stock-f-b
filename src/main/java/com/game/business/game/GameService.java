package com.game.business.game;


import com.game.business.game.dto.GameOrBrandDtoOut;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;

import java.util.List;

public interface GameService {

    List<GameCategoryEntity> getGameCategoryList();

    List<GameOrBrandDtoOut> getBrandList(Integer categoryId);

    List<GameOrBrandDtoOut> getGameList(Integer categoryId, Integer brandId);
}
