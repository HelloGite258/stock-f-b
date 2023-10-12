package com.game.business.exchange;

import com.game.business.exchange.dto.in.ExchangeInDto;

import javax.servlet.http.HttpServletRequest;

public interface ExchangeService {
    Boolean exchangeCode(HttpServletRequest request,ExchangeInDto exchangeInDto);
}
