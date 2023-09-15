package com.game.business.player;

import com.game.business.player.dto.in.PlayerLoginInDto;
import com.game.business.player.dto.out.PlayerLoginOutDto;
import org.jeecg.modules.system.dto.RegisterPlayerInDto;

import javax.servlet.http.HttpServletRequest;

public interface PlayerService {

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


    /**
     * 玩家退出登录
     *
     * @param servletRequest
     */
    void playerLoginOut(HttpServletRequest servletRequest);

    /**
     * 查询玩家基础信息
     *
     * @param servletRequest
     * @return
     */
    PlayerLoginOutDto queryPlayerBaseInfo(HttpServletRequest servletRequest);
}
