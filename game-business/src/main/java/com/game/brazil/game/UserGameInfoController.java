package com.game.brazil.game;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.net.UnknownHostException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserGameInfoController {

    @Resource
    private UserGameService gameService;

    @PostMapping("/gameUrl")
    @ApiOperation(value = "获取首页游戏列表", notes = "获取首页游戏列表")
    public ProResult<String> gameUrl(@RequestBody @Validated GameInfoDto gameInfoDto, HttpServletRequest httpServletRequest) throws UnknownHostException {
        return ProResult.success(gameService.gameUrl(gameInfoDto, httpServletRequest));
    }
}
