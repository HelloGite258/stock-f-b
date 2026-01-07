package com.game.brazil.take.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class TakeOrderInDto {
    //页
    @NotNull
    private Integer page;
    //提现状态
    private Integer status;

}
