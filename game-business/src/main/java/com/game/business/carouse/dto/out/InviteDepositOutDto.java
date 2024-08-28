package com.game.business.carouse.dto.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InviteDepositOutDto {
    @ApiModelProperty(value = "下级总充值金额")
    BigDecimal totalDepoitAmount=BigDecimal.ZERO;
    @ApiModelProperty(value = "可领取奖励金额")
    BigDecimal rewardAmount=BigDecimal.ZERO;
    @ApiModelProperty(value = "已领取奖励金额")
    BigDecimal receivedRewardAmount=BigDecimal.ZERO;

    @JsonIgnore
    Long carouseId;
    @JsonIgnore
    BigDecimal betAmountLimit;
    @JsonIgnore
    BigDecimal depositAmount=BigDecimal.ZERO;
}
