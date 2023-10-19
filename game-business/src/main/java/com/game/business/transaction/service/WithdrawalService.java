package com.game.business.transaction.service;

import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.business.transaction.dto.TransactionOutDto;
import com.game.business.transaction.dto.WithdrawalInDto;

public interface WithdrawalService {
    QueryDwDetailInfoOutDto subWithdrawal(WithdrawalInDto withdrawal);

    /**
     * 查询处理中的订单
     * @return
     */
    QueryDwDetailInfoOutDto queryProcessingOrder();

}
