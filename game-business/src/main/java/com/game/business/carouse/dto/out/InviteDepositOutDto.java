package com.game.business.carouse.dto.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.inviteDeposit.InviteDepositRewardParam;

import java.math.BigDecimal;

@Data
public class InviteDepositOutDto {
    @ApiModelProperty(value = "下级总充值金额")
    BigDecimal totalDepoitAmount=BigDecimal.ZERO;
    @ApiModelProperty(value = "可领取奖励金额")
    BigDecimal rewardAmount=BigDecimal.ZERO;
    @ApiModelProperty(value = "已领取奖励金额")
    BigDecimal receivedRewardAmount=BigDecimal.ZERO;
    @ApiModelProperty(value = "要求累充金额")
    BigDecimal accumulatedAmount=BigDecimal.ZERO;
    @ApiModelProperty(value = "赠送奖励比例")
    BigDecimal rewardMoneyRate=BigDecimal.ZERO;

    @JsonIgnore
    Long carouseId;
    @JsonIgnore
    BigDecimal betAmountLimit;
    @JsonIgnore
    BigDecimal depositAmount=BigDecimal.ZERO;

    @JsonIgnore
    InviteDepositRewardParam param;

}
