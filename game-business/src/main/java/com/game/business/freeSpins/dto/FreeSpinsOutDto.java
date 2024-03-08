package com.game.business.freeSpins.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class FreeSpinsOutDto {
    @ApiModelProperty(value = "下次摇奖时间")
    private LocalDateTime nextLotteryTime;

    @ApiModelProperty(value = "摇奖信息集合")
    private List<FreeLotteryInformationOutDto> freeLotteryInformationOutDtoList = new ArrayList<>();
}
