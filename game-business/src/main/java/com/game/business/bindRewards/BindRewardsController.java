package com.game.business.bindRewards;

import com.game.business.bindRewards.dto.BindRewardsInDto;
import com.game.business.bindRewards.dto.BindRewardsOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lw
 */
@RestController
@RequestMapping("bindRewards")
@Api(tags = "绑定奖励")
public class BindRewardsController {

    @Resource
    private BindRewardsService bindRewardsService;

    @PostMapping("bindRewardsQuery")
    @ApiOperation(value = "获取绑定活动信息", notes = "获取绑定活动信息")
    public ProResult<List<BindRewardsOutDto>> bindRewardsQuery() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(bindRewardsService.bindRewardsQuery(agentInfo.getId()));
    }

    @GetMapping("bindRewardsCollection")
    @ApiOperation(value = "绑定奖励领取", notes = "绑定奖励领取")
    public ProResult<?> bindRewardsCollection(@RequestParam("activityType") @ApiParam("活动类型") String activityType) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        BindRewardsInDto bindRewardsInDto = new BindRewardsInDto();
        bindRewardsInDto.setActivityType(activityType);
        bindRewardsInDto.setAgentId(agentInfo.getId());
        bindRewardsService.bindRewardsCollection(bindRewardsInDto);
        return ProResult.success();
    }

}
