//package com.game.business.turntableRewards;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.game.business.turntableRewards.dto.LotteryRecordOutDto;
//import com.game.business.turntableRewards.dto.RewardAmountOutDto;
//import com.game.business.turntableRewards.dto.TurntableRewardsOutDto;
//import com.game.business.turntableRewards.dto.WinningRecordOutDto;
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
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.annotation.Resource;
//import javax.validation.constraints.NotNull;
//
///**
// * @author 13676
// * @date 2023/12/26
// */
//@RestController
//@Validated
//@RequestMapping("/turntableRewards")
//@Api(tags = "转盘活动")
//public class TurntableRewardsController {
//    @Resource
//    private TurntableRewardsService turntableRewardsService;
//
//    @PassToken
//    @ApiOperation(value = "转盘活动-奖励金额", notes = "转盘活动-奖励金额")
//    @GetMapping("getTurntableActivityRewardAmount")
//    public ProResult<RewardAmountOutDto> getTurntableActivityRewardAmount() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(turntableRewardsService.getTurntableActivityRewardAmount(agentInfo.getId()));
//    }
//
//    @ApiOperation(value = "转盘活动-摇奖次数获取", notes = "转盘活动-摇奖次数获取")
//    @GetMapping("getShakeNumber")
//    public ProResult<TurntableRewardsOutDto> getShakeNumber() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(turntableRewardsService.getShakeNumber(agentInfo.getId()));
//    }
//
//    @ApiOperation(value = "转盘活动-摇奖", notes = "转盘活动-摇奖")
//    @GetMapping("getShake")
//    public ProResult<TurntableRewardsOutDto> getShake() {
//        return ProResult.success(turntableRewardsService.getShake());
//    }
//
//    @ApiOperation(value = "转盘活动-提现", notes = "转盘活动-提现")
//    @GetMapping("getWithdrawal")
//    public ProResult<?> getWithdrawal() {
//        turntableRewardsService.getWithdrawal();
//        return ProResult.success();
//    }
//
//    @PassToken
//    @ApiOperation(value = "转盘活动-提现摇奖记录", notes = "转盘活动-提现摇奖记录")
//    @GetMapping("getLotteryRecord")
//    public ProResult<IPage<LotteryRecordOutDto>> getLotteryRecord(@NotNull(message = "Cannot be empty") @ApiParam("页") Integer pageNo,
//                                                                  @NotNull(message = "Cannot be empty") @ApiParam("数量") Integer pageSize) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(turntableRewardsService.getLotteryRecord(agentInfo.getId(), pageNo, pageSize));
//    }
//
//    @PassToken
//    @ApiOperation(value = "转盘活动-其他玩家提现记录", notes = "转盘活动-其他玩家提现记录")
//    @GetMapping("getWinningRecord")
//    public ProResult<IPage<WinningRecordOutDto>> getWinningRecord(@NotNull(message = "Cannot be empty") @ApiParam("页") Integer pageNo,
//                                                                  @NotNull(message = "Cannot be empty") @ApiParam("数量") Integer pageSize) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(turntableRewardsService.getWinningRecord(agentInfo.getId(), pageNo, pageSize));
//    }
//}
