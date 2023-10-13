package com.game.business.withdrawal;

import com.game.business.transaction.dto.TransactionOutDto;
import com.game.business.withdrawal.dto.WithdrawalInDto;

import java.util.List;

public interface WithdrawalService {
    TransactionOutDto subWithdrawal(WithdrawalInDto withdrawal);

    List<TransactionOutDto> getWithdrawalOrderHistory(Integer orderType, Integer page, Integer pageSize);
}
