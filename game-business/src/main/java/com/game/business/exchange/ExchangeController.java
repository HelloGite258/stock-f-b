package com.game.business.exchange;

import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("exchange")
@Api(tags = "礼包码")
public class ExchangeController {
    @Resource
    ExchangeService exchangeService;

    @GetMapping("exchangeCode")
    @ApiOperation("礼包码兑换")
    public ProResult<?> exchangeCode(HttpServletRequest request, ExchangeInDto exchangeInDto) {
        exchangeService.exchangeCode(request,exchangeInDto);
        return ProResult.success();
    }
}
