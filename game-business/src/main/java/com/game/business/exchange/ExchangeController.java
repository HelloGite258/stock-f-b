package com.game.business.exchange;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.business.exchange.dto.in.QueryExchangeGiftListInDto;
import com.game.business.exchange.dto.out.QueryExchangeGiftListOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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

    @PostMapping("exchangeCode")
    @ApiOperation("礼包码兑换")
    public ProResult<?> exchangeCode(HttpServletRequest request, ExchangeInDto exchangeInDto) {
        exchangeService.exchangeCode(request,exchangeInDto);
        return ProResult.success();
    }

/*    @GetMapping("exchangeCode")
    @ApiOperation("获取兑换记录")
    public ProResult<IPage<QueryExchangeGiftListOutDto>> queryExchangeList(QueryExchangeGiftListInDto dto) {
        Page<QueryExchangeGiftListOutDto> page = new Page<>(dto.getPageNo(),dto.getPageSize());
        return ProResult.success(exchangeService.queryExchangeList(page, dto));
    }*/
}
