package com.game.business.exchange;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.business.exchange.dto.in.QueryExchangeGiftListInDto;
import com.game.business.exchange.dto.out.QueryExchangeGiftListOutDto;

import javax.servlet.http.HttpServletRequest;

public interface ExchangeService {
    void exchangeCode(HttpServletRequest request,ExchangeInDto exchangeInDto);
    IPage<QueryExchangeGiftListOutDto> queryExchangeList(Page<QueryExchangeGiftListOutDto> page, QueryExchangeGiftListInDto dto);
}
