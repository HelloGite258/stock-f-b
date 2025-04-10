package com.game.brazil.game;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.GiftOutDto;

import java.util.List;

public interface UserGameService {
    List<GameInfoDto> getGameSlotList();

    List<GameInfoDto> getGameTypeList(String playType);

    List<GiftOutDto> getGift();

}
