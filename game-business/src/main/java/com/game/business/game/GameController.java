package com.game.business.game;

import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GetGameLinkInDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("game")
public class GameController {

    @Resource
    GameService gameService;

    @PassToken
    @RequestMapping("getGameCategoryList")
    public ProResult<?> getGameCategoryList() {
        return ProResult.success(gameService.getGameCategoryList());
    }

    @PassToken
    @RequestMapping("getBrandList")
    public ProResult<?> getBrandList(Integer categoryId) {
        return ProResult.success(gameService.getBrandList(categoryId));
    }

    @PassToken
    @RequestMapping("getGameList")
    public ProResult<?> getGameList(Integer categoryId, Integer brandId) {
        return ProResult.success(gameService.getGameList(categoryId, brandId));
    }

    @GetMapping("getGameLink")
    public ProResult<?> getGameLink(GetGameLinkInDto dto) {
        return ProResult.success(gameService.getGameLink(dto));
    }

    @GetMapping("queryBrandSelectList")
    @ApiOperation(value = "获取游戏品牌下拉列表", notes = "获取游戏品牌下拉列表")
    public ProResult<List<GameBrandSelectListOutDto>> queryBrandSelectList() {
        return ProResult.success(gameService.queryBrandSelectList());
    }



}
