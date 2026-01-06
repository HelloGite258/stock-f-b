package com.game.brazil.take.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ChargingOrderInDto {
    /**
     * 1.今日 2.昨日
     */
    @NotNull
    private Integer type;
}
