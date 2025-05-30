package com.game.business.game.brand;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.business.game.dto.GameBrandOutDto;
import org.jeecg.modules.system.entity.brazil.GameInfoSwitchingEntity;

import java.util.List;

public interface GameBrandService {

    List<GameBrandOutDto> getBrandList(Long agentId);

    List<GameInfoDto> getBrBrandList(Long agentId,Integer category);

    List<GameInfoDto> getBrBrandList(String playType,Integer category, Long agentId);

    GameInfoSwitchingEntity queryGameSwitchingInfo(String gameId, Integer gameBrand, Long agentId);
}
