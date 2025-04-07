package com.game.brazil.player;

import com.game.brazil.player.dto.PlayerInfo;
import com.game.brazil.player.dto.PlayerLeverDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author 13676
 * @date 2025/4/5
 */
@RestController
@RequestMapping("/user")
public class PlayerLeverController {
    @Resource
    private PlayerLeverService playerLeverService;

    @RequestMapping("/user/vipLever")
    @ApiOperation(value = "玩家VIP等级查询-默认VIP等级集合", notes = "玩家VIP等级查询-默认VIP等级集合")
    public ProResult<PlayerLeverDto> getVipLever() {
        return ProResult.success(playerLeverService.getVipLever());
    }

    @RequestMapping("/user/gameUser")
    @ApiOperation(value = "玩家信息获取", notes = "玩家信息获取")
    public ProResult<PlayerInfo> getGameUser() {
        return ProResult.success(playerLeverService.getGameUser());
    }
}
