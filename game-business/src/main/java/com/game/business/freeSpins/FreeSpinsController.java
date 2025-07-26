//package com.game.business.freeSpins;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.game.business.freeSpins.dto.FreeRecordOutDto;
//import com.game.business.freeSpins.dto.FreeSpinsOutDto;
//import com.game.business.freeSpins.dto.FreeTurntableRewardsOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.annotation.Resource;
//import javax.validation.constraints.NotNull;
//
//
///**
// * @author Annd
// */
//@RestController
//@RequestMapping("freeSpins")
//@Api(tags = "每日登录转盘活动")
//public class FreeSpinsController {
//    @Resource
//    private FreeSpinsService freeSpinsService;
//
//    @PassToken
//    @GetMapping("freeSpinsQuery")
//    @ApiOperation(value = "获取每日登录转盘活动信息", notes = "获取每日登录转盘活动信息")
//    public ProResult<FreeSpinsOutDto> freeSpinsQuery() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(freeSpinsService.freeSpinsQuery(agentInfo.getId()));
//    }
//
//    @ApiOperation(value = "每日登录转盘活动-摇奖", notes = "每日登录转盘活动-摇奖")
//    @GetMapping("getFreeSpinsShake")
//    public ProResult<FreeTurntableRewardsOutDto> getFreeSpinsShake() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(freeSpinsService.getFreeSpinsShake(agentInfo.getId()));
//    }
//
//    @ApiOperation(value = "每日登录转盘活动-摇奖记录", notes = "每日登录转盘活动-摇奖记录")
//    @GetMapping("getLotteryRecord")
//    public ProResult<IPage<FreeRecordOutDto>> getLotteryRecord(@NotNull(message = "Cannot be empty") @ApiParam("页") Integer pageNo,
//                                                               @NotNull(message = "Cannot be empty") @ApiParam("数量") Integer pageSize) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(freeSpinsService.getLotteryRecord(agentInfo.getId(), pageNo, pageSize));
//    }
//
//    @ApiOperation(value = "每日登录转盘活动-中奖记录", notes = "每日登录转盘活动-中奖记录")
//    @GetMapping("getWinningRecord")
//    public ProResult<IPage<FreeRecordOutDto>> getWinningRecord(@NotNull(message = "Cannot be empty") @ApiParam("页") Integer pageNo,
//                                                                  @NotNull(message = "Cannot be empty") @ApiParam("数量") Integer pageSize) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(freeSpinsService.getWinningRecord(agentInfo.getId(), pageNo, pageSize));
//    }
//}
