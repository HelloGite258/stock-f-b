package com.game.business.depositWheel;

import com.game.business.depositWheel.dto.DepositWheelOutDto;

import com.game.business.depositWheel.dto.DepositTurntableRewardsOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author Annd
 */
@RestController
@RequestMapping("depositWheel")
@Api(tags = "存款转盘活动")
public class DepositWheelController {
    @Resource
    private DepositWheelService depositWheelService;

    @PassToken
    @GetMapping("depositWheelQuery")
    @ApiOperation(value = "获取存款转盘活动信息", notes = "获取存款转盘活动信息")
    public ProResult<DepositWheelOutDto> depositWheelQuery() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(depositWheelService.depositWheelQuery(agentInfo.getId()));
    }

    @ApiOperation(value = "存款转盘活动-摇奖", notes = "存款转盘活动-摇奖")
    @GetMapping("getDepositWheelShake")
    public ProResult<DepositTurntableRewardsOutDto> getDepositWheelShake() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(depositWheelService.getDepositWheelShake(agentInfo.getId()));
    }
}
