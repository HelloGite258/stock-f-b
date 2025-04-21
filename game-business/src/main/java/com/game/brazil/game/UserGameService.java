package com.game.brazil.game;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.GiftOutDto;

import javax.servlet.http.HttpServletRequest;
import java.net.UnknownHostException;
import java.util.List;

public interface UserGameService {
    List<GameInfoDto> getGameSlotList();

    List<GameInfoDto> getGameTypeList(String playType);

    List<GiftOutDto> getGift();

    String gameUrl(GameInfoDto gameInfoDto, HttpServletRequest httpServletRequest) throws UnknownHostException;
}
