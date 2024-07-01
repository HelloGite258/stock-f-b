package com.game.business.transaction.service;

import com.game.business.transaction.dto.DepositInDto;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;

import javax.servlet.http.HttpServletRequest;

public interface DepositService {

    QueryDwDetailInfoOutDto submitDeposit(DepositInDto depositInDto, HttpServletRequest request);

}
