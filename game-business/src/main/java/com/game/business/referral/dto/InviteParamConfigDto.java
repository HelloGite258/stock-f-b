package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InviteParamConfigDto {
    @ApiModelProperty("需要邀请人数")
    Integer inviteNum;//邀请人数
    @ApiModelProperty("需要充值金额")
    BigDecimal depositSum;//充值金额
    @ApiModelProperty("奖励金额")
    BigDecimal rewardMoney;//奖励金额
    @ApiModelProperty("状态-0不可领取 1待领取 2已领取")
    Integer rewardStatus;

}
