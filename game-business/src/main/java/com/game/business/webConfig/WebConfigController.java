//package com.game.business.webConfig;
//
//import com.game.business.registration.RegistrationConfigurationService;
//import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;
//import com.game.business.webConfig.dto.out.MaintainConfigOutDto;
//import com.game.business.webConfig.dto.out.WebConfigOutDto;
//import com.game.business.webConfig.dto.out.WebNavigationButtonInfoOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/config")
//@Api(tags = "网站配置相关")
//public class WebConfigController {
//
//    @Resource
//    private WebConfigService webConfigService;
//
//    @Resource
//    RegistrationConfigurationService registrationConfigurationService;
//
//
//    @PassToken
//    @GetMapping("/webConfig")
//    @ApiOperation(value = "获取网站配置", notes = "获取网站配置")
//    public ProResult<Map<String, WebConfigOutDto>> webConfigList() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        Map<String, WebConfigOutDto> map = webConfigService.webConfigList(agentInfo.getId());
//        Map<String, WebConfigOutDto> result = new HashMap<>();
//        if (map != null) {
//            //只要类型为1的
//            for (String key : map.keySet()) {
//                WebConfigOutDto config = map.get(key);
//                if (config.getConfigType() == 1) {
//                    result.put(key, config);
//                }
//            }
//            return ProResult.success(result);
//        } else {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1035);
//        }
//    }
//
//    @PassToken
//    @GetMapping("/registerConfig")
//    @ApiOperation(value = "获取注册配置", notes = "获取注册配置")
//    public ProResult<Map<String, RegistrationConfigurationOutDto>> RegistrationConfigurationList() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(registrationConfigurationService.RegistrationConfigurationList(agentInfo.getId()));
//    }
//
//
//    @PassToken
//    @GetMapping("/webNavigationButtonInfo")
//    @ApiOperation(value = "网站导航栏配置", notes = "网站导航栏配置")
//    public ProResult<List<WebNavigationButtonInfoOutDto>> queryWebNavigationButtonInfo() {
//        return ProResult.success(webConfigService.queryWebNavigationButtonInfo(ThreadLocalUserData.getAgent().getSiteId()));
//    }
//
//    @PassToken
//    @GetMapping("/queryMaintainData")
//    @ApiOperation(value = "网站维护配置", notes = "网站维护配置")
//    public ProResult<MaintainConfigOutDto> queryMaintainData() {
//        return ProResult.success(webConfigService.queryMaintainData());
//    }
//    @PassToken
//    @PostMapping("/changeMaintainData")
//    @ApiOperation(value = "网站维护配置", notes = "网站维护配置")
//    public ProResult<?> changeMaintainData(@RequestBody MaintainConfigOutDto data) {
//        webConfigService.changeMaintainData(data);
//        return ProResult.success();
//    }
//
//
//}
