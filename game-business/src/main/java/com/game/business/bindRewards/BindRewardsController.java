//package com.game.business.bindRewards;
//
//import com.game.business.bindRewards.dto.BindRewardsInDto;
//import com.game.business.bindRewards.dto.BindRewardsOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import javax.validation.constraints.NotEmpty;
//
///**
// * @author Annd
// */
//@RestController
//@RequestMapping("bindRewards")
//@Api(tags = "绑定奖励")
//@Validated
//public class BindRewardsController {
//
//    @Resource
//    private BindRewardsService bindRewardsService;
//
//    @PassToken
//    @GetMapping("bindRewardsQuery")
//    @ApiOperation(value = "获取绑定活动信息", notes = "获取绑定活动信息")
//    public ProResult<BindRewardsOutDto> bindRewardsQuery() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(bindRewardsService.bindRewardsQuery(agentInfo.getId()));
//    }
//
//    @GetMapping("bindRewardsCollection")
//    @ApiOperation(value = "绑定奖励领取", notes = "绑定奖励领取")
//    public ProResult<?> bindRewardsCollection(@RequestParam("activityType") @ApiParam("活动类型") @NotEmpty(message = "Cannot be empty") String activityType) {
//        BindRewardsInDto bindRewardsInDto = new BindRewardsInDto();
//        bindRewardsInDto.setActivityType(activityType);
//        bindRewardsInDto.setAgentId(ThreadLocalUserData.getAgent().getId());
//        bindRewardsService.bindRewardsCollection(bindRewardsInDto);
//        return ProResult.success();
//    }
//
//    @GetMapping("appDownloadReward")
//    @ApiOperation(value = "APP下载奖励领取", notes = "APP下载奖励领取")
//    public ProResult<?> appDownloadReward() {
//        bindRewardsService.appDownloadReward();
//        return ProResult.success();
//    }
//}
