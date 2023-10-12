package com.game.business.registration;

import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/registration")
public class RegistrationConfigurationfoController {
    @Resource
    RegistrationConfigurationService registrationConfigurationService;

    @PassToken
    @GetMapping("/registrationList")
    public ProResult<Map<String, RegistrationConfigurationOutDto>> RegistrationConfigurationList(){
        return ProResult.success(registrationConfigurationService.RegistrationConfigurationList());
    }
}
