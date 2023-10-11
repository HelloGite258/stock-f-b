package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.business.deposit.dto.DepositOutDto;

import java.util.List;

public interface DepositService {

    DepositOutDto submitDeposit(DepositInDto depositInDto);

    List<DepositOutDto> getDepositOrderHistory(Integer orderType, Integer page, Integer pageSize);
}
