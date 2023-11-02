package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChangePlayerOutDto {
    @ApiModelProperty("邀请玩家总数")
    Integer changePlayerInfoCount=0;

    @ApiModelProperty("邀请成功总数")
    Integer effectivePlayerCount=0;

    @ApiModelProperty("邀请活动有效人数-用于判断宝箱是否可领取")
    Integer carouseInvalidCount=0;

    @ApiModelProperty("获得邀请彩金总计")
    BigDecimal rewardMoneySum=BigDecimal.ZERO;
}
