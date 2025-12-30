package com.game.brazil.game;

import com.game.brazil.take.dto.OrderHistoryInDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;


public interface UserGameService {

    OrderHistoryOutDto getWithdrawalOrder();

    void getWithdrawalOrder(OrderHistoryInDto orderHistoryInDto);


}
