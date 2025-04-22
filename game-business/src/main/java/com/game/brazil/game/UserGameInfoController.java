package com.game.brazil.game;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.UserInviteConfigDto;
import com.game.brazil.game.dto.UserInviteConfigInDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.net.UnknownHostException;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserGameInfoController {

    @Resource
    private UserGameService gameService;

    @PostMapping("/gameUrl")
    @ApiOperation(value = "获取游戏链接", notes = "获取游戏链接")
    public ProResult<String> gameUrl(@RequestBody @Validated GameInfoDto gameInfoDto, HttpServletRequest httpServletRequest) throws UnknownHostException {
        return ProResult.success(gameService.gameUrl(gameInfoDto, httpServletRequest));
    }

    @PassToken
    @GetMapping("/getInvite")
    @ApiOperation(value = "获取邀请活动配置", notes = "获取邀请活动")
    public ProResult<UserInviteConfigDto> getInvite() {
        return ProResult.success(gameService.getInvite());
    }


    @PostMapping("/getInvite")
    @ApiOperation(value = "领取对应邀请宝箱奖励", notes = "领取对应邀请宝箱奖励")
    public ProResult<?> getInviteCarouseReward(@RequestBody @Validated UserInviteConfigInDto userInviteConfigInDto,
                                               HttpServletRequest request) {
        gameService.getInvite(userInviteConfigInDto.getId(), request);
        return ProResult.success();
    }
}
