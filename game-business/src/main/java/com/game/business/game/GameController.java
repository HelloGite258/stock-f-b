package com.game.business.game;

import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GetGameLinkInDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.beans.factory.annotation.Value;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("game")
@Api(tags = "游戏相关")
public class GameController {

    @Resource
    GameService gameService;

    @PassToken
    @ApiOperation(value = "获取游戏第一级 游戏分类", notes = "获取游戏第二级 游戏分类")
    @GetMapping("getGameCategoryList")
    public ProResult<?> getGameCategoryList() {
        return ProResult.success(gameService.getGameCategoryList());
    }

    @PassToken
    @ApiOperation(value = "获取游戏第二级 游戏品牌", notes = "获取游戏第二级 游戏品牌")
    @GetMapping("getBrandList")
    public ProResult<?> getBrandList(@ApiParam("游戏分类id") Integer categoryId) {
        return ProResult.success(gameService.getBrandList(categoryId));
    }

    @PassToken
    @ApiOperation(value = "获取游戏第三级 游戏", notes = "获取游戏第三级 游戏")
    @GetMapping("getGameList")
    public ProResult<?> getGameList(@ApiParam("游戏分类id") Integer categoryId, @ApiParam("游戏品牌id") Integer brandId) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        String cacheKey=agentInfo.getId()+":"+categoryId+":"+brandId;
        return ProResult.success(gameService.getGameList(agentInfo.getId(),categoryId, brandId,cacheKey));
    }

    @GetMapping("getGameLink")
    @ApiOperation(value = "获取游戏跳转链接", notes = "获取游戏跳转链接")
    public ProResult<?> getGameLink(GetGameLinkInDto dto, HttpServletRequest request) {
        return ProResult.success(gameService.getGameLink(dto,request));
    }

    @GetMapping("queryBrandSelectList")
    @ApiOperation(value = "获取游戏品牌下拉列表", notes = "获取游戏品牌下拉列表")
    public ProResult<List<GameBrandSelectListOutDto>> queryBrandSelectList() {
        return ProResult.success(gameService.queryBrandSelectList());
    }



}
