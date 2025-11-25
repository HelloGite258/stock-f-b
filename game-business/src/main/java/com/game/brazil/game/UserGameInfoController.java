package com.game.brazil.game;

import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.HideInDto;
import com.game.brazil.game.dto.UserInviteConfigDto;
import com.game.brazil.game.dto.UserInviteConfigInDto;
import com.game.brazil.take.dto.OrderHistoryInDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import com.game.common.annotation.token.PassOrigin;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.HandlerMethod;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.net.UnknownHostException;

@Slf4j
@RestController
@RequestMapping("/user")
@Api(tags = "新-用户相关功能")
public class UserGameInfoController {

    @Resource
    private UserGameService gameService;

    @Resource
    private BuildGameLogService buildGameLogService;

    @Resource
    private HideInfoService hideInfoService;

    @PostMapping("/gameUrl")
    @ApiOperation(value = "获取游戏链接", notes = "获取游戏链接")
    public ProResult<String> gameUrl(@RequestBody @Validated GameInfoDto gameInfoDto) throws UnknownHostException {
        return ProResult.success(gameService.gameUrl(gameInfoDto));
    }

    @PostMapping("/gameUrl2")
    @ApiOperation(value = "获取游戏链接", notes = "获取游戏链接")
    public ProResult<String> gameUrl2(@RequestBody @Validated GameInfoDto gameInfoDto) throws UnknownHostException {
        return ProResult.success(gameService.gameUrl2(gameInfoDto));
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

    @GetMapping("/getWithdrawalOrder")
    @ApiOperation(value = "获取最新的提现订单", notes = "获取最新的提现订单")
    public ProResult<OrderHistoryOutDto> getWithdrawalOrder() {
        return ProResult.success(gameService.getWithdrawalOrder());
    }


    @PostMapping("/getWithdrawalOrder")
    @ApiOperation(value = "获取最新的提现订单", notes = "获取最新的提现订单")
    public ProResult<?> getWithdrawalOrder(@RequestBody @Validated OrderHistoryInDto orderHistoryInDto) {
        gameService.getWithdrawalOrder(orderHistoryInDto);
        return ProResult.success();
    }


    @GetMapping("/buildGameLogByPlayer")
    @ApiOperation(value = "生成提现、金币日志", notes = "生成提现、金币日志")
    @PassToken
    public ProResult<?> getWithdrawalOrder(Long playerId, BigDecimal amount) {
        buildGameLogService.buildGameLogByPlayer(playerId, amount);
        return ProResult.success();
    }

    @PassToken
    @PassOrigin
    @PostMapping("/updateHide")
    @ApiOperation(value = "修改隐藏今日任务", notes = "修改隐藏今日任务")
    public ProResult<?> setUpdateHide(@RequestBody HideInDto hideInDto) {
        return ProResult.success(hideInfoService.setUpdateHide(hideInDto));
    }

    @PassToken
    @PassOrigin
    @GetMapping("/getHide")
    @ApiOperation(value = "获取今日隐藏任务", notes = "获取今日隐藏任务")
    public ProResult<?> getHide() {
        return ProResult.success(hideInfoService.getHide());
    }

}
