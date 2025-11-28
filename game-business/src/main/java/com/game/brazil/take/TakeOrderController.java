package com.game.brazil.take;

import com.game.brazil.take.dto.*;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/user")
public class TakeOrderController {

    @Resource
    private TakeOrderService takeOrderService;

    @GetMapping("/takeGameAddHistory")
    @ApiOperation(value = "投注打码任务", notes = "投注打码任务")
    public ProResult<List<TakeOrderOutDto>> takeGameAddHistory() {
        return ProResult.success(takeOrderService.takeGameAddHistory());
    }

    @GetMapping("/takeGameAddHistory2")
    @ApiOperation(value = "新投注打码任务", notes = "新投注打码任务")
    public ProResult<TakeOrderDto> takeGameAddHistory2() {
        return ProResult.success(takeOrderService.takeGameAddHistory2());
    }

    @PostMapping("/OrderHistory")
    @ApiOperation(value = "充值提现记录", notes = "充值提现记录")
    public ProResult<OrderOutDto> orderHistory(@Validated @RequestBody TakeOrderInDto takeOrderInDto) {
        OrderOutDto outDto;
        if(takeOrderInDto.getAccountType()!=null&&takeOrderInDto.getAccountType()==1){
            outDto=takeOrderService.orderUsdtHistory(takeOrderInDto);
        }else{
            outDto=takeOrderService.orderHistory(takeOrderInDto);
        }
        return ProResult.success(outDto);
    }

    @PostMapping("/takeOrder")
    @ApiOperation(value = "提现申请", notes = "提现申请")
    public ProResult<?> takeOrder(@Validated @RequestBody TakeWithdrawalOrderInDto takeWithdrawalOrderInDto) {
        takeOrderService.takeOrder(takeWithdrawalOrderInDto);
        return ProResult.success();
    }

    @PostMapping("/bettingHistory")
    @ApiOperation(value = "投注记录", notes = "投注记录")
    public ProResult<OrderOutDto> bettingHistory(@Validated @RequestBody TakeOrderInDto takeOrderInDto) {
        return ProResult.success(takeOrderService.bettingHistory(takeOrderInDto));
    }
    @PostMapping("/bettingHistoryGgl")
    @ApiOperation(value = "投注记录-刮刮乐", notes = "投注记录-刮刮乐")
    public ProResult<OrderOutDto> bettingHistoryGgl(@Validated @RequestBody TakeOrderInDto takeOrderInDto) {
        return ProResult.success(takeOrderService.bettingHistoryGgl(takeOrderInDto));
    }

}
