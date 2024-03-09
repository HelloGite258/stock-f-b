package com.game.business.freeSpins.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FreeSpinsOutDto {
    @ApiModelProperty(value = "摇奖次数")
    private Integer orderNumber = 0;

    @ApiModelProperty(value = "摇奖倒计时")
    private Long nextLotteryTime;

    @ApiModelProperty(value = "摇奖信息集合")
    private List<FreeLotteryInformationOutDto> freeLotteryInformationOutDtoList = new ArrayList<>();
}
