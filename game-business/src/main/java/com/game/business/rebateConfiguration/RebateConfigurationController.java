//package com.game.business.rebateConfiguration;
//
//import com.game.business.rebateConfiguration.dto.RebateConfigurationAwardDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.annotation.Resource;
//
//@RestController
//@Api(tags = "VIP累计投注返奖")
//@Validated
//@RequestMapping("rebateConfiguration")
//public class RebateConfigurationController {
//    @Resource
//    private RebateConfigurationService rebateConfigurationService;
//
//    @PassToken
//    @GetMapping("rebateConfigurationConfig")
//    @ApiOperation(value = "VIP累计投注返奖-配置信息", notes = "VIP累计投注返奖-配置信息")
//    public ProResult<RebateConfigurationAwardDto> rebateConfigurationConfig() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(rebateConfigurationService.rebateConfigurationConfig(agentInfo.getId()));
//    }
//
//    @PostMapping("rebateConfigurationReceive")
//    @ApiOperation(value = "VIP累计投注返奖-奖励领取", notes = "VIP累计投注返奖-奖励领取")
//    public ProResult<?> rebateConfigurationReceive() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        rebateConfigurationService.rebateConfigurationReceive(agentInfo.getId());
//        return ProResult.success();
//    }
//}
