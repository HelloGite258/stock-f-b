package com.game.brazil.game;

import com.game.brazil.take.dto.OrderHistoryInDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


@Slf4j
@RestController
@RequestMapping("/user")
@Api(tags = "新-用户相关功能")
public class UserGameInfoController {

    @Resource
    private UserGameService gameService;


    @GetMapping("/getWithdrawalOrder")
    @ApiOperation(value = "获取最新的提现订单", notes = "获取最新的提现订单")
    public ProResult<OrderHistoryOutDto> getWithdrawalOrder() {
        return ProResult.success(gameService.getWithdrawalOrder());
    }


    @PostMapping("/getWithdrawalOrder")
    @ApiOperation(value = "获取最新的提现订单", notes = "获取最新的提现订单")
    public ProResult<?> getWithdrawalOrder(@RequestBody @Validated OrderHistoryInDto orderHistoryInDto) {
        gameService.getWithdrawalOrder(orderHistoryInDto);
        return ProResult.success();
    }

}
