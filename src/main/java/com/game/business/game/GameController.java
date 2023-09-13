package com.game.business.game;

import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("game")
public class GameController {

    /*@Resource
    AgentGameService agentGameService;*/

    @PassToken
    @RequestMapping("getCategoryList")
    public ProResult<?> getCategoryList() {
        return ProResult.success();
    }

    @PassToken
    @RequestMapping("getGameList")
    public ProResult<?> getGameList(String category) {
        return ProResult.success();
    }

    @PassToken
    @RequestMapping("getMainConfig")
    public ProResult<?> getMainConfig() {
        return ProResult.success();
    }

}
