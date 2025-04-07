package com.game.brazil.player;

import com.game.brazil.player.dto.PlayerInfo;
import com.game.brazil.player.dto.PlayerLeverDto;

/**
 * @author 13676
 * @date 2025/4/6
 */
public interface PlayerLeverService {
    PlayerLeverDto getVipLever();

    PlayerInfo getGameUser();
}
