package com.game.brazil.take;

import com.game.brazil.take.dto.*;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/user")
public class TakeOrderController {

    @Resource
    private TakeOrderService takeOrderService;

    @PostMapping("/orderHistory")
    @ApiOperation(value = "提现记录", notes = "提现记录")
    public ProResult<?> orderHistory(@Validated @RequestBody TakeOrderInDto takeOrderInDto) {
        return ProResult.success(takeOrderService.orderHistory(takeOrderInDto));
    }

    @PostMapping("/takeOrder")
    @ApiOperation(value = "提现申请", notes = "提现申请")
    public ProResult<?> takeOrder(@Validated @RequestBody TakeWithdrawalOrderInDto takeWithdrawalOrderInDto) {
        takeOrderService.takeOrder(takeWithdrawalOrderInDto);
        return ProResult.success();
    }

    @GetMapping("/selectElectricityOutDtoList")
    @ApiOperation(value = "电桩列表", notes = "电桩列表")
    public ProResult<?> selectElectricityOutDtoList() {
        return ProResult.success(takeOrderService.selectElectricityOutDtoList());
    }

    @PostMapping("/startCharging")
    @ApiOperation(value = "电桩下单", notes = "电桩下单")
    public ProResult<?> startCharging(@RequestBody @Validated ElectricityInDto electricityInDto) {
        takeOrderService.startCharging(electricityInDto);
        return ProResult.success();
    }

    @PostMapping("/chargingOrder")
    @ApiOperation(value = "电桩订单详情", notes = "电桩订单详情")
    public ProResult<?> chargingOrder(@RequestBody @Validated ChargingOrderInDto chargingOrderInDto) {
        return ProResult.success(takeOrderService.chargingOrder(chargingOrderInDto));
    }

    @PostMapping("/chargingOrderList")
    @ApiOperation(value = "充电记录", notes = "充电记录")
    public ProResult<?> chargingOrderList(@RequestBody @Validated ChargingOrderInfo chargingOrderInfo) {
        return ProResult.success(takeOrderService.chargingOrderList(chargingOrderInfo));
    }

    @PostMapping("/chargingOrderTotal")
    @ApiOperation(value = "总充电用量", notes = "总充电用量")
    public ProResult<?> chargingOrderTotal(@RequestBody @Validated ChargingOrderInfo chargingOrderInfo) {
        return ProResult.success(takeOrderService.chargingOrderTotal(chargingOrderInfo));
    }

}
