package com.game.brazil.web;

import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Api(tags = "网站默认配置")
@RequestMapping("/web")
public class BaseWebConfigController {

    @Resource
    private BaseWebConfigService baseWebConfigService;

    @GetMapping("/queryCsList")
    @PassToken
    @ApiOperation(value = "网站配置", notes = "网站配置")
    public ProResult<Object> queryCsList() {
        return ProResult.success(baseWebConfigService.queryCsList());
    }
}
