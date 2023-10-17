package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("deposit")
public class DepositController {

    @Resource
    DepositService depositService;

    /**
     * 玩家充值
     *
     * @param deposit 充值参数
     * @return 生成的订单
     */
    @ApiOperation(value = "玩家充值", notes = "玩家充值")
    @RequestMapping("submitDeposit")
    public ProResult<?> submitDeposit(@RequestBody DepositInDto deposit) {
        return ProResult.success(depositService.submitDeposit(deposit));
    }

    /**
     * 玩家获取充值历史
     *
     * @param page     分页参数
     * @param pageSize 分页参数
     * @return 充值历史
     */
    @ApiOperation(value = "玩家获取充值历史", notes = "玩家获取充值历史")
    @RequestMapping("getDepositOrderHistory")
    public ProResult<?> getDepositOrderHistory(Integer orderType, Integer page, Integer pageSize) {
        return ProResult.success(depositService.getDepositOrderHistory(orderType, page, pageSize));
    }

}
