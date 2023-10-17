package com.game.business.webConfig;

import com.game.business.registration.RegistrationConfigurationService;
import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/config")
@Api(tags = "网站配置相关")
public class WebConfigController {

    @Resource
    private WebConfigService webConfigService;

    @Resource
    RegistrationConfigurationService registrationConfigurationService;


    @PassToken
    @GetMapping("/webConfig")
    @ApiOperation(value = "获取网站配置", notes = "获取网站配置")
    public ProResult<?> webConfigList() {
        AgentInfo agentInfo= ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return ProResult.success(webConfigService.webConfigList(agentInfo.getId()));
    }
    @PassToken
    @GetMapping("/registerConfig")
    @ApiOperation(value = "获取注册配置", notes = "获取注册配置")
    public ProResult<Map<String, RegistrationConfigurationOutDto>> RegistrationConfigurationList(){
        AgentInfo agentInfo= ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return ProResult.success(registrationConfigurationService.RegistrationConfigurationList(agentInfo.getId()));
    }

}
