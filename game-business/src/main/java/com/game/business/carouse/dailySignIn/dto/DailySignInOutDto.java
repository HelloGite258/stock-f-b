package com.game.business.carouse.dailySignIn.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class DailySignInOutDto {

    @ApiModelProperty(value = "连续签到天数")
    private Integer signInDay = 0;
    @ApiModelProperty(value = "上次签到时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signInDate;
    @ApiModelProperty(value = "今日是否签到")
    private Boolean isSignIn=false;
    @ApiModelProperty(value = "今日是否领取过奖励")
    private Boolean claimRewards=false;
    @ApiModelProperty(value = "今日投注")
    private BigDecimal betToday = BigDecimal.ZERO;
    @ApiModelProperty(value = "今日充值")
    private BigDecimal depositToday = BigDecimal.ZERO;
    @ApiModelProperty(value = "签到需求投注")
    private BigDecimal betAmount = BigDecimal.ZERO;
    @ApiModelProperty(value = "签到需求充值")
    private BigDecimal depositAmount = BigDecimal.ZERO;
    @ApiModelProperty(value = "说明-html文本")
    private String description;
    @ApiModelProperty(value = "活动奖励列表")
    private List<SignInParamDto> signInParam = new ArrayList<>();

}
