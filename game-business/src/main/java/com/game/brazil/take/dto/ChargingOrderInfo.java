package com.game.brazil.take.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ChargingOrderInfo {
    //页
    @NotNull
    private Integer page;
    //订单状态
    private Integer status;

    private String startTime;

    private String endTime;
}
