package com.game.business.transaction.service;

import com.game.business.transaction.dto.DepositInDto;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;

public interface DepositService {

    QueryDwDetailInfoOutDto submitDeposit(DepositInDto depositInDto);

    void pushOrder(QueryDwDetailInfoOutDto dto);
}
