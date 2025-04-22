package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Yu
 * date 2023-11-06 14:50
 * Version 1.0
 * @ClassName InviteConfigDto
 * @Description TODO
 */
@Data
public class InviteConfigDto {
    @ApiModelProperty("被邀请人-需求打码量")
    BigDecimal betWater;//需求打码量
    @ApiModelProperty("被邀请人-需要充值次数")
    Integer depositCount;//需要充值次数
    @ApiModelProperty("被邀请人-需要充值金额")
    BigDecimal depositSum;//需要充值金额
    @ApiModelProperty("邀请人-已领取的总奖励")
    BigDecimal totalSum;//需要充值金额

    @ApiModelProperty("奖励列表")
    List<InviteParamConfigDto> rewardList;
}
