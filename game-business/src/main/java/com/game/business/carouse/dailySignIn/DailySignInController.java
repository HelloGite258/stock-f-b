package com.game.business.carouse.dailySignIn;

import com.game.business.carouse.dailySignIn.dto.DailySignInOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("dailySignIn")
@Api(tags = "签到奖励")
public class DailySignInController {

    @Resource
    private DailySignInService dailySignInService;

    @GetMapping("getMySignInToday")
    @ApiOperation(value = "获取我当天的签到奖励领取情况", notes = "获取我当天的签到奖励领取情况")
    public ProResult<DailySignInOutDto> getMySignInToday() {
        return ProResult.success(dailySignInService.getMySignInToday());
    }

    @GetMapping("getSignInCarouseInfo")
    @ApiOperation(value = "获取签到活动列表", notes = "获取签到活动列表")
    public ProResult<List<SignInParamDto>> getSignInReward() {
        return ProResult.success(dailySignInService.getSignInReward());
    }

    @GetMapping("getMySignInReward")
    @ApiOperation(value = "领取我当天的签到奖励", notes = "领取我当天的签到奖励-返回为空说明签到成功没有奖励")
    public ProResult<?> getMySignInReward() {
        return ProResult.success(dailySignInService.getMySignInReward());
    }

}
