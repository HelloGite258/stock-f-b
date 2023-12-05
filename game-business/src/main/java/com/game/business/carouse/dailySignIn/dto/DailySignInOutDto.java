package com.game.business.carouse.dailySignIn.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamDto;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DailySignInOutDto {

    @ApiModelProperty(value = "连续签到天数")
    private Integer signInDay = 0;

    @ApiModelProperty(value = "今日是否签到")
    boolean isSignIn;

    @ApiModelProperty(value = "今日是否领取过奖励")
    boolean claimRewards=false;

    @ApiModelProperty(value = "今日投注")
    BigDecimal betToday;

    @ApiModelProperty(value = "活动奖励列表")
    List<SignInParamDto> signInParam;

}
