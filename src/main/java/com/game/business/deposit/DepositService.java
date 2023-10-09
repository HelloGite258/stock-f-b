package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.business.deposit.dto.DepositOutDto;

public interface DepositService {

    DepositOutDto playerDeposit(DepositInDto depositInDto);

}
