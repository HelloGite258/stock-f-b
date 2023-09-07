package com.game.business.game.controller;

import com.game.utils.formatting.ProResult;
import org.jeecg.modules.gameoc.game.service.AgentGameService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("game")
public class GameController {

    @Resource
    AgentGameService agentGameService;

    @RequestMapping("getCategoryList")
    public ProResult<?> getCategoryList() {
        return ProResult.success();
    }

    @RequestMapping("getGameList")
    public ProResult<?> getGameList(String category) {
        return ProResult.success();
    }

    @RequestMapping("getMainConfig")
    public ProResult<?> getMainConfig() {
        return ProResult.success();
    }

}
