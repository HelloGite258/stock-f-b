package com.game.brazil.game;

import com.game.brazil.game.dto.HideInDto;
import com.game.brazil.game.dto.HideOutDto;

public interface HideInfoService {
    HideOutDto setUpdateHide(HideInDto hideInDto);

    HideOutDto getHide();
}
