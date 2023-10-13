package com.game.business.withdrawal;

import com.game.business.withdrawal.dto.WithdrawalInDto;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("withdrawal")
public class WithdrawalController {

    @Resource
    WithdrawalService withdrawalService;

    @RequestMapping("subWithdrawal")
    public ProResult<?> subWithdrawal(@RequestBody WithdrawalInDto withdrawal) {
        return ProResult.success(withdrawalService.subWithdrawal(withdrawal));
    }

    /**
     * 玩家获取充值历史
     *
     * @param page     分页参数
     * @param pageSize 分页参数
     * @return 充值历史
     */
    @RequestMapping("getWithdrawalOrderHistory")
    public ProResult<?> getWithdrawalOrderHistory(Integer payType, Integer page, Integer pageSize) {
        return ProResult.success(withdrawalService.getWithdrawalOrderHistory(payType, page, pageSize));
    }
}
