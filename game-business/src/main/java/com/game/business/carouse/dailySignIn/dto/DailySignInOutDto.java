package com.game.business.carouse.dailySignIn.dto;

import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DailySignInOutDto {

    boolean isSign;

    BigDecimal betAmountLimit = BigDecimal.ZERO;

    BigDecimal rewardMoney = BigDecimal.ZERO;

    WelfareDeliveryLogsOutDto rewardEntity;
}
