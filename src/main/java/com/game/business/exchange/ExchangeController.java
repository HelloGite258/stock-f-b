package com.game.business.exchange;

import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("exchange")
public class ExchangeController {
    @Resource
    ExchangeService exchangeService;

    @GetMapping("exchangeCode")
    public ProResult<?> exchangeCode(HttpServletRequest request, ExchangeInDto exchangeInDto) {
        Boolean returnMessage=exchangeService.exchangeCode(request,exchangeInDto);
        if(returnMessage){
            return ProResult.successMessage("兑换成功");
        }
        return ProResult.errorMessage("兑换码不存在或已使用");
    }
}
