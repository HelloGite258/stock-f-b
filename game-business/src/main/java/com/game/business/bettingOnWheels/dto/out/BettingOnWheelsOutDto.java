package com.game.business.bettingOnWheels.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class BettingOnWheelsOutDto {
    @ApiModelProperty(value = "摇奖次数")
    private Integer drawsNumber = 0;

    @ApiModelProperty(value = "当前投注局数")
    private Integer currentNumber = 0;

    @ApiModelProperty(value = "转盘集合信息")
    private List<LotteryOutDto> lotteryOutDtoList = new ArrayList<>();

    @ApiModelProperty(value = "投注集合信息")
    private List<BetOutDto> betOutDtoList = new ArrayList<>();
}
