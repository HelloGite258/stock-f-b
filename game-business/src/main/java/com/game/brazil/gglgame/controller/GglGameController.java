package com.game.brazil.gglgame.controller;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.gglgame.dto.GglGamePlayOutDto;
import com.game.brazil.gglgame.dto.HomeGameItemDto;
import com.game.brazil.gglgame.service.GglGameService;
import com.game.common.annotation.token.PassToken;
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
@RequestMapping("/gglGame")
public class GglGameController {
    @Resource
    GglGameService gglGameService;

    @GetMapping("/gameList")
    @ApiOperation(value = "游戏列表", notes = "游戏列表")
    @PassToken
    public ProResult<List<HomeGameItemDto>> gameList(HttpServletRequest request) throws UnknownHostException {
        return ProResult.success(gglGameService.queryHomeGameList());
    }




    @PostMapping("/playGame/{gameId}")
    @ApiOperation(value = "开始游戏", notes = "开始游戏")
    public ProResult<GglGamePlayOutDto> playGglGmae(@PathVariable("gameId") Integer gameId, HttpServletRequest request) throws UnknownHostException {
        return ProResult.success(gglGameService.playGglGmae(gameId,request));
    }



}
