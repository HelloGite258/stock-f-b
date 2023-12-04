package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author 13676
 * @date 2023/12/3
 */
@Data
public class SubordinateEventsOutDto {

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "统计开始日期")
    private String startTime;

    @ApiModelProperty(value = "统计结束日期")
    private String endTime;

    @ApiModelProperty(value = "游戏品牌")
    private String gameName;

    @ApiModelProperty(value = "具体游戏")
    private String operateType;

    @ApiModelProperty(value = "操作金额")
    private String operateMoney;

    @ApiModelProperty(value = "返佣比例")
    private String referralOdds;

    @ApiModelProperty(value = "返佣等级")
    private String referralLevel;

    @ApiModelProperty(value = "代理佣金")
    private String agentCommission;
}
