package com.game.business.carouse.dailySignIn;

import com.game.business.carouse.dailySignIn.dto.DailySignInOutDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamDto;

import java.util.List;

public interface DailySignInService {

    DailySignInOutDto getMySignInToday();

    List<SignInParamDto> getSignInReward();

    WelfareDeliveryLogsOutDto getMySignInReward();
}
