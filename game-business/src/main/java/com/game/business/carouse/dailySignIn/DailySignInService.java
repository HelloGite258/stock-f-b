package com.game.business.carouse.dailySignIn;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;

public interface DailySignInService {

    WelfareDeliveryLogsOutDto getMySignInToday();

    GameCarouseInfoOutDto getSignInReward();

    WelfareDeliveryLogsOutDto getMySignInReward();
}
