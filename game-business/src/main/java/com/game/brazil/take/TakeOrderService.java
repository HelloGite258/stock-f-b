package com.game.brazil.take;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.brazil.take.dto.*;

import java.util.List;

public interface TakeOrderService {

    IPage<OrderHistoryOutDto> orderHistory(TakeOrderInDto takeOrderInDto);

    OrderOutDto orderUSDTHistory(TakeOrderInDto takeOrderInDto);

    void takeOrder(TakeWithdrawalOrderInDto takeWithdrawalOrderInDto);

    Object selectElectricityOutDtoList();

    void startCharging(ElectricityInDto electricityInDto);

    Object chargingOrder(ChargingOrderInDto chargingOrderInDto);

    Object chargingOrderTotal(ChargingOrderInfo chargingOrderInfo);

    Object chargingOrderList(ChargingOrderInfo chargingOrderInfo);
}
