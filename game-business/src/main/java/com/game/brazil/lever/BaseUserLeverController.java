package com.game.brazil.lever;

import com.game.brazil.user.dto.UserLeverDto;
import com.game.brazil.user.dto.UserLeverVipDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/user")
public class BaseUserLeverController {

    @Resource
    private BaseUserLeverService baseUserLeverService;

    @GetMapping("/vipLever")
    @ApiOperation(value = "玩家VIP等级查询-默认VIP等级集合", notes = "玩家VIP等级查询-默认VIP等级集合")
    public ProResult<UserLeverDto> getVipLever() {
        return ProResult.success(baseUserLeverService.getVipLever());
    }

    @GetMapping("/vipLever/{userId}")
    @ApiOperation(value = "玩家奖励记录", notes = "玩家奖励记录")
    public ProResult<UserLeverVipDto> getLever(@PathVariable("userId") Long userId) {
        return ProResult.success(baseUserLeverService.getLever(userId));
    }
    @GetMapping("/vipLever/create")
    @ApiOperation(value = "玩家奖励领取", notes = "玩家奖励领取")
    public ProResult<?> getVipReward() {
        baseUserLeverService.getVipReward();
        return ProResult.success();
    }
    @PostMapping("/vipLeverUp")
    @ApiOperation(value = "玩家vip升级", notes = "玩家vip升级")
    public ProResult<?> vipLeverUp() {
        baseUserLeverService.vipLeverUp();
        return ProResult.success();
    }

}
