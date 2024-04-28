package com.game.business.game.brand;

import com.game.business.game.dto.GameBrandOutDto;

import java.util.List;

public interface GameBrandService {

    List<GameBrandOutDto> getBrandList(Long agentId);

}
