package com.game.business.bettingOnWheels;

import com.game.business.bettingOnWheels.dto.in.BettingOnWheelsInDto;
import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsOutDto;
import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsWinningOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author Annd
 */
@RestController
@RequestMapping("bettingOnWheels")
@Api(tags = "每日投注转盘")
@Validated
public class BettingOnWheelsController {
    @Resource
    private BettingOnWheelsService bettingOnWheelsService;

    @PassToken
    @GetMapping("bettingOnWheelsQuery")
    @ApiOperation(value = "获取每日投注转盘活动信息", notes = "获取每日投注转盘活动信息")
    public ProResult<BettingOnWheelsOutDto> bettingOnWheelsQuery() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(bettingOnWheelsService.bettingOnWheelsQuery(agentInfo.getId()));
    }

    @PostMapping("bindRewardsCollection")
    @ApiOperation(value = "每日投注转盘-摇奖", notes = "每日投注转盘-摇奖")
    public ProResult<BettingOnWheelsWinningOutDto> bettingOnWheelsLottery() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(bettingOnWheelsService.bettingOnWheelsLottery(agentInfo.getId()));
    }

    @PostMapping("bettingOnWheelsRewardCollection")
    @ApiOperation(value = "每日投注转盘-摇奖次数领取", notes = "每日投注转盘-摇奖次数领取")
    public ProResult<?> bettingOnWheelsRewardCollection(@RequestBody @Validated BettingOnWheelsInDto bettingOnWheelsInDto) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        bettingOnWheelsService.bettingOnWheelsRewardCollection(agentInfo.getId(),bettingOnWheelsInDto.getActivityType());
        return ProResult.success();
    }
}
