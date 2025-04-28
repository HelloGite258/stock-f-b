package com.game.brazil.take;

import com.game.brazil.take.dto.OrderOutDto;
import com.game.brazil.take.dto.TakeOrderInDto;
import com.game.brazil.take.dto.TakeOrderOutDto;
import com.game.brazil.take.dto.TakeWithdrawalOrderInDto;

import java.util.List;

public interface TakeOrderService {

    List<TakeOrderOutDto> takeGameAddHistory();

    OrderOutDto orderHistory(TakeOrderInDto takeOrderInDto);

    void takeOrder(TakeWithdrawalOrderInDto takeWithdrawalOrderInDto);

    OrderOutDto bettingHistory(TakeOrderInDto takeOrderInDto);
}
