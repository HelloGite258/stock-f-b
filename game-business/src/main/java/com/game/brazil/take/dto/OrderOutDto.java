package com.game.brazil.take.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrderOutDto {
    private List<OrderHistoryOutDto> list = new ArrayList<>();

}
