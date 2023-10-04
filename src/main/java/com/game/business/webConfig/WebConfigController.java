package com.game.business.webConfig;

import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("webComfig")
public class WebConfigController {

    @Resource
    private WebConfigService webConfigService;

    @PassToken
    @RequestMapping("webConfigList")
    public ProResult<?> webConfigList() {
        return ProResult.success(webConfigService.webConfigList());
    }
}
