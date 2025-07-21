//package com.game.business.depositBonus;
//
//import com.game.business.depositBonus.dto.DepositBonusOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.annotation.Resource;
//import java.util.List;
//
///**
// * @author Annd
// */
//@RestController
//@RequestMapping("depositBonus")
//@Api(tags = "额外首存红利")
//public class DepositBonusController {
//
//    @Resource
//    private DepositBonusService depositBonusService;
//
//    @PassToken
//    @GetMapping("depositBonusQuery")
//    @ApiOperation(value = "获取额外首存红利活动信息", notes = "获取额外首存红利活动信息")
//    public ProResult<List<DepositBonusOutDto>> depositBonusQuery() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(depositBonusService.depositBonusQuery(agentInfo.getId()));
//    }
//
//    @PostMapping("depositBonusReceive")
//    @ApiOperation(value = "额外首存红利领取", notes = "额外首存红利领取")
//    public ProResult<?> depositBonusReceive() {
////        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
////        if (agentInfo == null) {
////            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
////        }
////        depositBonusService.depositBonusReceive(agentInfo.getId());
//        return ProResult.success();
//    }
//}
