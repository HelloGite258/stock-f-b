package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChargingOrderInfoOutDto {
    //电桩编号
    private Long electricityId;

    //使用电量
    private BigDecimal electricityPerMinute;

    //支付金额
    private BigDecimal electricityPerAmount;

    //剩余金额
    private BigDecimal remainingAmount;

    //预存金额
    private BigDecimal preAmount;

    //申请时间
    private String createTime;

    //使用状态 0.待充电 1.正在使用 2.无效 3.结束
    private Integer operateStatus;

    //冻结状态
    private Boolean isFreeze;

    //充电开始时间
    private String startTime;

    //充电结束时间
    private String endTime;
}
