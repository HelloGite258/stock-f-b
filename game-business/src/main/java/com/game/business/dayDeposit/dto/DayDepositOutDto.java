package com.game.business.dayDeposit.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 每日充值奖励返回实体类
 * @author lw 2023-11-13
 *
 */
@Data
public class DayDepositOutDto {

    @ApiModelProperty(value = "需要充值多少金额 必须等于该充值金额才能领取")
    BigDecimal depositAmountLimit;

    @ApiModelProperty(value = "赠送奖励金额")
    BigDecimal rewardMoney;

    @ApiModelProperty(value = "可领取次数")
    Integer dayNum;

    @ApiModelProperty(value = "已领取次数")
    Integer receivedNum;

    @ApiModelProperty(value = "是否达到领取条件")
    private Boolean bindingStatus = false;

}
