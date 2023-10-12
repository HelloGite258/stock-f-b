package com.game.business.carouse;

import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("carouse")
public class GameCarouseInfoController {

    @Resource
    private GameCarouseInfoService gameCarouseInfoService;

    @PassToken
    @RequestMapping("gameCarouseInfoList")
    public ProResult<?> gameCarouseInfoList(HttpServletRequest servletRequest) {
        return ProResult.success(gameCarouseInfoService.gameCarouseInfoList(servletRequest));
    }

    @PassToken
    @RequestMapping("gameCarouseInfoById")
    public ProResult<?> gameCarouseInfoById(@RequestParam(name = "id", required = true) Long id) {
        return ProResult.success(gameCarouseInfoService.gameCarouseInfoById(id));
    }
}
