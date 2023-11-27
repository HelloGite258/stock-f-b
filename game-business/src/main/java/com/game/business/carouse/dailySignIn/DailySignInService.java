package com.game.business.carouse.dailySignIn;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamConfigDto;

public interface DailySignInService {

    WelfareDeliveryLogsOutDto getMySignInToday();

    SignInParamConfigDto getSignInReward();

    WelfareDeliveryLogsOutDto getMySignInReward();
}
