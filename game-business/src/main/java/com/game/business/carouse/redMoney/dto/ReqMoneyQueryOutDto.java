package com.game.business.carouse.redMoney.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.redMoney.RedMoneyParamDto;

import java.util.Date;

@Data
public class ReqMoneyQueryOutDto {
    @ApiModelProperty(value = "下次触发时间")
    String nextTriggerTime;
    @ApiModelProperty(value = "当前时间")
    String nowTime;
    @ApiModelProperty(value = "触发倒计时(秒)")
    Long timeLeft=-1l;
    @ApiModelProperty(value = "是否触发")
    Boolean isTrigger=false;
    @ApiModelProperty(value = "本轮是否领取")
    Boolean isClick=false;

    @JsonIgnore
    @ApiModelProperty(value = "触发时间")
    String tiggerTime;
    @JsonIgnore
    @ApiModelProperty(value = "参数dto")
    RedMoneyParamDto paramDto;
    @JsonIgnore
    @ApiModelProperty(value = "活动id")
    Long carouseId;
}
