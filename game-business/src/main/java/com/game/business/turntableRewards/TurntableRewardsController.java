package com.game.business.turntableRewards;

import com.game.business.turntableRewards.dto.RewardAmountOutDto;
import com.game.business.turntableRewards.dto.TurntableRewardsOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author 13676
 * @date 2023/12/26
 */
@RestController
@RequestMapping("/turntableRewards")
@Api(tags = "转盘活动")
public class TurntableRewardsController {
    @Resource
    private TurntableRewardsService turntableRewardsService;

    @ApiOperation(value = "转盘活动-奖励金额", notes = "转盘活动-奖励金额")
    @GetMapping("getTurntableActivityRewardAmount")
    public ProResult<List<RewardAmountOutDto>> getTurntableActivityRewardAmount() {
        return ProResult.success(turntableRewardsService.getTurntableActivityRewardAmount());
    }

    @ApiOperation(value = "转盘活动-摇奖次数获取", notes = "转盘活动-摇奖次数获取")
    @GetMapping("getShakeNumber")
    public ProResult<TurntableRewardsOutDto> getShakeNumber() {
        return ProResult.success(turntableRewardsService.getShakeNumber());
    }

    @ApiOperation(value = "转盘活动-摇奖", notes = "转盘活动-摇奖")
    @GetMapping("getShake")
    public ProResult<TurntableRewardsOutDto> getShake() {
        return ProResult.success(turntableRewardsService.getShake());
    }

    @ApiOperation(value = "转盘活动-提现", notes = "转盘活动-提现")
    @GetMapping("getWithdrawal")
    public ProResult<?> getWithdrawal() {
        turntableRewardsService.getWithdrawal();
        return ProResult.success();
    }
}
