package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("deposit")
@Api(tags = "玩家充值相关")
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
    @PostMapping("submitDeposit")
    public ProResult<QueryDwDetailInfoOutDto> submitDeposit(@RequestBody @Validated DepositInDto deposit) {
        return ProResult.success(depositService.submitDeposit(deposit));
    }



}
