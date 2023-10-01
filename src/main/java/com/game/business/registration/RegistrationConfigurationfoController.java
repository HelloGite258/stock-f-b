package com.game.business.registration;

import com.game.business.registration.dto.out.RegistrationConfigurationfoOutDto;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/registration")
public class RegistrationConfigurationfoController {
    @Resource
    RegistrationConfigurationfoService registrationConfigurationfoService;

    @GetMapping("/registrationList")
    public ProResult<List<RegistrationConfigurationfoOutDto>> RegistrationConfigurationfoList(){
        return ProResult.success(registrationConfigurationfoService.RegistrationConfigurationfoList());
    }
}
