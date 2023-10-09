package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;

public interface DepositService {

    Object submitDeposit(DepositInDto deposit);
}
