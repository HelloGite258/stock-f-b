package com.game.business.transaction.service;

import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.business.transaction.dto.WithdrawalInDto;
import com.game.business.transaction.dto.WithdrawalRequiredOutDto;

public interface WithdrawalService {
    QueryDwDetailInfoOutDto subWithdrawal(WithdrawalInDto withdrawal);

    /**
     * 查询处理中的订单
     *
     * @return 处理中的订单
     */
    QueryDwDetailInfoOutDto queryProcessingOrder();

    /**
     * 获取玩家的提现要求
     *
     * @param limitType 提现类型 1 银行 2 虚拟币
     * @return 提现要求
     */
    WithdrawalRequiredOutDto getDepositWithdrawalRequired(Integer limitType);

    /**
     * 获取玩家的存款要求
     *
     * @param limitType 提现类型 1 银行 2 虚拟币
     * @return 存款要求
     */
    WithdrawalRequiredOutDto getQueryDepositRestrictions(Integer limitType);
}
