package com.game.brazil.take.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class TakeOrderDto {
    //剩余需要打码任务
    private BigDecimal remaining_coding_tasks;

    private List<TakeOrderOutDto> takeOrderOutDtos = new ArrayList<>();
}
