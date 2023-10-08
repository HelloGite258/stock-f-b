package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("deposit")
public class DepositController {

    @Resource
    DepositService depositService;

    @RequestMapping("submitDeposit")
    public ProResult<?> submitDeposit(@RequestBody DepositInDto deposit) {
        return ProResult.success();
    }

}
