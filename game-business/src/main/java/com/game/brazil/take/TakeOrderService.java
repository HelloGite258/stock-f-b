package com.game.brazil.take;

import com.game.brazil.take.dto.*;

import java.util.List;

public interface TakeOrderService {


    OrderOutDto orderHistory(TakeOrderInDto takeOrderInDto);

    OrderOutDto orderUsdtHistory(TakeOrderInDto takeOrderInDto);

    void takeOrder(TakeWithdrawalOrderInDto takeWithdrawalOrderInDto);

    Object selectElectricityOutDtoList();

    void startCharging(ElectricityInDto electricityInDto);

    Object chargingOrder(ChargingOrderInDto chargingOrderInDto);
}
