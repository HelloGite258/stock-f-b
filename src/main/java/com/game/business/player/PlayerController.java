package com.game.business.player;

import com.game.business.player.dto.in.PlayerLoginInDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import org.jeecg.modules.system.dto.RegisterPlayerInDto;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("player")
public class PlayerController {
    @Resource
    PlayerService playerService;

    @PassToken
    @RequestMapping("register")
    public ProResult<?> register(@RequestBody RegisterPlayerInDto dto) {
        playerService.registerPlayer(dto);
        return ProResult.success();
    }

    @PassToken
    @RequestMapping("login")
    public ProResult<?> login(@RequestBody PlayerLoginInDto dto) {
        return ProResult.success(playerService.playerLogin(dto));
    }


}
