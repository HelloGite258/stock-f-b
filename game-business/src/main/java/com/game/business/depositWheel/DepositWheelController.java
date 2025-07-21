//package com.game.business.depositWheel;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.game.business.depositWheel.dto.in.DepositWheelInDto;
//import com.game.business.depositWheel.dto.out.DepositRecordOutDto;
//import com.game.business.depositWheel.dto.out.DepositWheelOutDto;
//
//import com.game.business.depositWheel.dto.out.DepositTurntableRewardsOutDto;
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
//import javax.validation.constraints.NotNull;
//import java.util.List;
//
///**
// * @author Annd
// */
//@RestController
//@RequestMapping("depositWheel")
//@Api(tags = "存款转盘活动")
//public class DepositWheelController {
//    @Resource
//    private DepositWheelService depositWheelService;
//
//    @PassToken
//    @GetMapping("depositWheelQuery")
//    @ApiOperation(value = "获取存款转盘活动信息", notes = "获取存款转盘活动信息")
//    public ProResult<List<DepositWheelOutDto>> depositWheelQuery() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(depositWheelService.depositWheelQuery(agentInfo.getId()));
//    }
//
//    @ApiOperation(value = "存款转盘活动-摇奖", notes = "存款转盘活动-摇奖")
//    @PostMapping("getDepositWheelShake")
//    public ProResult<DepositTurntableRewardsOutDto> getDepositWheelShake(@RequestBody @Validated DepositWheelInDto dto) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(depositWheelService.getDepositWheelShake(agentInfo.getId(), dto));
//    }
//
//    @ApiOperation(value = "存款转盘活动-摇奖记录", notes = "存款转盘活动-摇奖记录")
//    @GetMapping("getLotteryRecord")
//    public ProResult<IPage<DepositRecordOutDto>> getLotteryRecord(@NotNull(message = "Cannot be empty") @ApiParam("页") Integer pageNo,
//                                                                  @NotNull(message = "Cannot be empty") @ApiParam("数量") Integer pageSize) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(depositWheelService.getLotteryRecord(agentInfo.getId(), pageNo, pageSize));
//    }
//
//    @ApiOperation(value = "存款转盘活动-中奖记录", notes = "存款转盘活动-中奖记录")
//    @GetMapping("getWinningRecord")
//    public ProResult<IPage<DepositRecordOutDto>> getWinningRecord(@NotNull(message = "Cannot be empty") @ApiParam("页") Integer pageNo,
//                                                                  @NotNull(message = "Cannot be empty") @ApiParam("数量") Integer pageSize) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(depositWheelService.getWinningRecord(agentInfo.getId(), pageNo, pageSize));
//    }
//}
