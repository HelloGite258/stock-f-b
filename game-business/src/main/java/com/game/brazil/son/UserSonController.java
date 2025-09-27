package com.game.brazil.son;

import com.game.brazil.son.dto.*;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;


@RestController
@RequestMapping("/user")
public class UserSonController {

    @Resource
    private UserSonService userSonService;

    @GetMapping("/userSon")
    @ApiOperation(value = "玩家邀请数据", notes = "玩家邀请数据")
    public ProResult<UserSonOutDto> getUserSon() {
        return ProResult.success(userSonService.getUserSon());
    }

    @GetMapping("/userSon/reward")
    @ApiOperation(value = "代理佣金领取", notes = "代理佣金领取")
    public ProResult<?> getUserSonReward(HttpServletRequest request) {
        userSonService.getAgentReward(request);
        return ProResult.success();
    }

    @GetMapping("/userSon/{type}")
    @ApiOperation(value = "玩家邀请数据", notes = "玩家邀请数据")
    public ProResult<UserSonTypeOutDto> getUserTypeSon(@PathVariable Integer type) {
        return ProResult.success(userSonService.getUserTypeSon(type));
    }

    @PutMapping("/userSon/{id}")
    @ApiOperation(value = "玩家邀请数据", notes = "玩家邀请数据")
    public ProResult<?> putUserTypeSon(@PathVariable Long id,@RequestBody UserSonInDto userSonInDto) {
        return ProResult.success(userSonService.getUserTypeSon(id,userSonInDto));
    }

    @PutMapping("/userSon/sonDetail")
    @ApiOperation(value = "玩家邀请详情数据", notes = "玩家邀请详情数据")
    public ProResult<List<UserSonDetailOutDto>> sonDetail(@RequestBody UserSonInDto userSonInDto) {
        return ProResult.success(userSonService.querySonDetail(userSonInDto));
    }

    @GetMapping("/userSon/bonusList")
    @ApiOperation(value = "玩家邀请奖金历史数据", notes = "玩家邀请奖金历史数据")
    public ProResult<List<UserSonBonusListOutDto>> sonDetail(Integer type) {
        return ProResult.success(userSonService.queryRewardBonus(type));
    }
}
