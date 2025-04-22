package com.game.brazil.game;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.GiftOutDto;
import com.game.brazil.game.dto.UserInviteConfigDto;
import com.game.business.referral.dto.InviteConfigDto;

import javax.servlet.http.HttpServletRequest;
import java.net.UnknownHostException;
import java.util.List;

public interface UserGameService {
    List<GameInfoDto> getGameSlotList();

    List<GameInfoDto> getGameTypeList(String playType);

    List<GiftOutDto> getGift();

    String gameUrl(GameInfoDto gameInfoDto, HttpServletRequest httpServletRequest) throws UnknownHostException;

    UserInviteConfigDto getInvite();

    void getInvite(Integer inviteNum, HttpServletRequest request);
}
