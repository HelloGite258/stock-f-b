package com.game.brazil.game;

import com.alibaba.fastjson.JSONArray;
import com.game.brazil.game.dto.*;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/image")
public class UserGameController {

    @Resource
    private UserGameService gameService;

    @GetMapping("/pg")
    @ApiOperation(value = "获取首页游戏列表", notes = "获取首页游戏列表")
    @PassToken
    public ProResult<List<GameInfoDto>> getGameSlotList() {
        return ProResult.success(gameService.getGameSlotList("Slots"));
    }

    @GetMapping("/pg2")
    @ApiOperation(value = "获取首页游戏热门游戏", notes = "获取首页游戏热门游戏")
    @PassToken
    public ProResult<List<GameInfoDto>> pg2(@RequestParam(name = "brandId", required = false) Integer brandId,
                                            @RequestParam(name = "categoryId", required = false) Integer categoryId) {
        return ProResult.success(gameService.getGameSlotList(brandId,categoryId));
    }

    @GetMapping("/ng")
    @ApiOperation(value = "根据品牌获取游戏列表", notes = "根据品牌获取游戏列表")
    @PassToken
    public ProResult<List<GameInfoDto>> getGameTypeList(@RequestParam(name = "playType") String playType,
                                                        @RequestParam(name = "category", defaultValue = "slot") String category) {
        return ProResult.success(gameService.getGameTypeList(playType, category));
    }

    @GetMapping("/ng2")
    @ApiOperation(value = "根据品牌分类获取游戏列表", notes = "根据品牌分类获取游戏列表")
    @PassToken
    public ProResult<List<GameInfoDto>> getGameTypeList(@RequestParam(name = "brandId") Integer brandId,
                                                        @RequestParam(name = "categoryId") Integer categoryId) {
        return ProResult.success(gameService.getGameTypeList(brandId, categoryId));
    }

    @GetMapping("/blist")
    @ApiOperation(value = "获取品牌列表", notes = "获取品牌列表")
    @PassToken
    public ProResult<List<String>> getGameTypeList(@RequestParam(name = "category", defaultValue = "2") Integer category) {
        return ProResult.success(gameService.getGameBrandList(category));
    }

    @GetMapping("/gift")
    @ApiOperation(value = "活动图片", notes = "活动图片")
    @PassToken
    public ProResult<List<GiftOutDto>> getGift() {
        return ProResult.success(gameService.getGift());
    }


    @GetMapping("/gift/{id}")
    @ApiOperation(value = "获取活动配置参数", notes = "获取活动配置参数")
    @PassToken
    public ProResult<JSONArray> getGift(@PathVariable Integer id) {
        return ProResult.success(gameService.getGiftParams(id));
    }

    @GetMapping("/gift/totalDepositReward")
    @ApiOperation(value = "获取累充-活动配置参数", notes = "获取累充-活动配置参数")
    @PassToken
    public ProResult<List<TotalDepositParamDto>> getGiftParamsType22() {
        return ProResult.success(gameService.getGiftParamsType22());
    }

    @PostMapping("/gift/clickTotalDepositReward")
    @ApiOperation(value = "领取对应累充奖励", notes = "领取对应累充奖励")
    public ProResult<?> clickTotalDepositReward(@RequestParam Integer index, HttpServletRequest request) {
        gameService.clickTotalDepositReward(index);
        return ProResult.success();
    }

}
