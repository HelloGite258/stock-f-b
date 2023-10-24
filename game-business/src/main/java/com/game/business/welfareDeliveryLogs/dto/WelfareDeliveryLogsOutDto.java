package com.game.business.welfareDeliveryLogs.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WelfareDeliveryLogsOutDto {

    private Long id;
    /**
     * 活动类型
     */
    @ApiModelProperty("活动类型 3 投注返奖")
    private Integer welfareType;
    /**
     * 奖励金额
     */
    @ApiModelProperty("奖励金额")
    private BigDecimal operateAmount;
    /**
     * 奖励状态 0 未领取 1 已领取 2 已失效
     */
    @ApiModelProperty("奖励状态 0 未领取 1 已领取 2 已失效")
    private Integer status;
    /**
     * 奖励领取时间
     */
    @ApiModelProperty("奖励领取时间")
    private LocalDateTime clickTime;
    /**
     * 交易id
     */
    @ApiModelProperty("交易id")
    private String txid;

}
