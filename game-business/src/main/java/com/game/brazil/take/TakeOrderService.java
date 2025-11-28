package com.game.brazil.take;

import com.game.brazil.take.dto.*;

import java.util.List;

public interface TakeOrderService {

    List<TakeOrderOutDto> takeGameAddHistory();

    TakeOrderDto takeGameAddHistory2();

    OrderOutDto orderHistory(TakeOrderInDto takeOrderInDto);

    OrderOutDto orderUsdtHistory(TakeOrderInDto takeOrderInDto);

    void takeOrder(TakeWithdrawalOrderInDto takeWithdrawalOrderInDto);

    OrderOutDto bettingHistory(TakeOrderInDto takeOrderInDto);

    OrderOutDto bettingHistoryGgl(TakeOrderInDto takeOrderInDto);
}
