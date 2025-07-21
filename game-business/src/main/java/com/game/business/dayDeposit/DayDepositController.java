//package com.game.business.dayDeposit;
//
//import com.game.business.dayDeposit.dto.DayDepositOutDto;
//import com.game.business.dayDeposit.dto.RechargeCommissionOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import java.math.BigDecimal;
//import java.util.List;
//
///**
// * @author lw
// */
//@RestController
//@RequestMapping("dayDeposit")
//@Api(tags = "每日充值奖励")
//public class DayDepositController {
//
//    @Resource
//    private DayDepositService dayDepositService;
//
//    @PassToken
//    @GetMapping("dayDepositQuery")
//    @ApiOperation(value = "获取每日充值活动信息", notes = "获取每日充值活动信息")
//    public ProResult<List<DayDepositOutDto>> dayDepositQuery() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(dayDepositService.dayDepositQuery(agentInfo.getId()));
//    }
//
//    @GetMapping("dayDepositCollection")
//    @ApiOperation(value = "每日充值活动领取", notes = "每日充值活动领取")
//    public ProResult<?> dayDepositCollection(@RequestParam("depositAmountLimit") @ApiParam("充值金额") BigDecimal depositAmountLimit) {
///*        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        DayDepositInDto dayDepositInDto = new DayDepositInDto();
//        dayDepositInDto.setDepositAmountLimit(depositAmountLimit);
//        dayDepositInDto.setAgentId(agentInfo.getId());
//        dayDepositService.dayDepositCollection(dayDepositInDto);*/
//        return ProResult.success();
//    }
//
//    @PassToken
//    @GetMapping("rechargeCommissionQuery")
//    @ApiOperation(value = "获取充值返佣活动信息", notes = "获取充值返佣活动信息")
//    public ProResult<RechargeCommissionOutDto> rechargeCommissionQuery() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(dayDepositService.rechargeCommissionQuery(agentInfo.getId()));
//    }
//}
