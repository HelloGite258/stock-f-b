package com.game.brazil.web;

import com.game.brazil.user.dto.GameBaseSetOutDto;
import com.game.brazil.user.dto.NoticeDto;
import com.game.brazil.user.dto.UserLeverDto;
import com.game.brazil.user.dto.VipBottom;

import java.util.List;

public interface BaseWebConfigService {
    GameBaseSetOutDto getGameBaseSet();

    List<NoticeDto> postGameBaseSet();

    List<VipBottom> getVipBottom();

    UserLeverDto getVipLever();
}
