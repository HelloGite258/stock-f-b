package com.game.business.betRebate;

import com.game.business.betRebate.dto.BetRebateInDto;
import com.game.business.betRebate.dto.BetRebateOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("betRebate")
@Api(tags = "下注返利")
public class BetRebateController {
    @Resource
    private BetRebateService betRebateService;

    @PassToken
    @GetMapping("betRebateQuery")
    @ApiOperation(value = "获取下注返利活动信息", notes = "获取下注返利活动信息")
    public ProResult<List<BetRebateOutDto>> betRebateQuery() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(betRebateService.betRebateQuery(agentInfo.getId()));
    }

    @PostMapping("betRebateReceive")
    @ApiOperation(value = "下注返利领取", notes = "下注返利领取")
    public ProResult<?> betRebateReceive(@RequestBody BetRebateInDto betRebateInDto) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        betRebateService.betRebateReceive(betRebateInDto, agentInfo.getId());
        return ProResult.success();
    }
}
