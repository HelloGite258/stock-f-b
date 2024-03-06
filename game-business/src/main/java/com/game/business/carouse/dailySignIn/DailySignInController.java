package com.game.business.carouse.dailySignIn;

import com.game.business.carouse.dailySignIn.dto.DailySignInOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("dailySignIn")
@Api(tags = "签到奖励")
public class DailySignInController {

    @Resource
    private DailySignInService dailySignInService;

    @GetMapping("getSignInCarouseInfo")
    @ApiOperation(value = "获取签到活动列表", notes = "获取签到活动列表")
    @PassToken
    public ProResult<DailySignInOutDto> getSignInReward() {
        return ProResult.success(dailySignInService.getSignInReward());
    }

    @GetMapping("clickSignIn")
    @ApiOperation(value = "签到", notes = "签到")
    public ProResult<?> clickSignIn() {
        dailySignInService.clickSignIn();
        return ProResult.success();
    }

    @GetMapping("getMySignInReward")
    @ApiOperation(value = "领取我当天的签到奖励", notes = "领取我当天的签到奖励")
    public ProResult<?> getMySignInReward() {
        return ProResult.success(dailySignInService.getMySignInReward());
    }

}
