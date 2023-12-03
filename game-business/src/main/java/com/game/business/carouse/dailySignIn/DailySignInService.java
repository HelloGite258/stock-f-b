package com.game.business.carouse.dailySignIn;

import com.game.business.carouse.dailySignIn.dto.DailySignInOutDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;

public interface DailySignInService {

    DailySignInOutDto getSignInReward();

    WelfareDeliveryLogsOutDto getMySignInReward();

    void clickSignIn();
}
