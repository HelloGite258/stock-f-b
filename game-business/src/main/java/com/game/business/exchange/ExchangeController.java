package com.game.business.exchange;

import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author lw
 * @date 2023-11-20
 */
@RestController
@RequestMapping("exchange")
@Api(tags = "礼包码")
public class ExchangeController {

    @Resource
    private ExchangeService exchangeService;

    @PostMapping("exchangeCode")
    @ApiOperation("礼包码兑换")
    public ProResult<?> exchangeCode(@RequestBody ExchangeInDto exchangeInDto) {
        exchangeService.exchangeCode(exchangeInDto);
        return ProResult.success();
    }

}
