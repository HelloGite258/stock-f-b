package com.game.business.depositWheel.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class DepositWheelOutDto {
    @ApiModelProperty(value = "摇奖次数")
    private Integer orderNumber = 0;

    @ApiModelProperty(value = "充值金额")
    private BigDecimal chargeAmount;

    @ApiModelProperty(value = "活动类型")
    private Integer activityType;

    @ApiModelProperty(value = "摇奖信息集合")
    private List<LotteryInformationOutDto> lotteryInformationOutDtoList = new ArrayList<>();
}
