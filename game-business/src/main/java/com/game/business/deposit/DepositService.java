package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.business.transaction.dto.TransactionOutDto;

import java.util.List;

public interface DepositService {

    QueryDwDetailInfoOutDto submitDeposit(DepositInDto depositInDto);

}
