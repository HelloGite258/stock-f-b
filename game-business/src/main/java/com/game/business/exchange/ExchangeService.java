package com.game.business.exchange;

import com.game.business.exchange.dto.in.ExchangeInDto;

import javax.servlet.http.HttpServletRequest;

public interface ExchangeService {
    void exchangeCode(HttpServletRequest request,ExchangeInDto exchangeInDto);
}
