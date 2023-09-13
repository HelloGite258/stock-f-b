package com.game.business.game.service;

import com.game.business.dto.in.PlayerLoginInDto;
import com.game.business.dto.out.PlayerLoginOutDto;
import org.jeecg.modules.system.dto.RegisterPlayerInDto;

import javax.servlet.http.HttpServletRequest;

public interface GameCommonService {

    /**
     * 玩家注册
     * @param dto
     */
    void registerPlayer(RegisterPlayerInDto dto, HttpServletRequest servletRequest);

    /**
     * 玩家登录
     *
     * @param dto
     * @return
     */
    PlayerLoginOutDto playerLogin(PlayerLoginInDto dto, HttpServletRequest servletRequest);
}
