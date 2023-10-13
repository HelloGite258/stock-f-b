package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.business.transaction.dto.TransactionOutDto;

import java.util.List;

public interface DepositService {

    TransactionOutDto submitDeposit(DepositInDto depositInDto);

    List<TransactionOutDto> getDepositOrderHistory(Integer orderType, Integer page, Integer pageSize);
}
