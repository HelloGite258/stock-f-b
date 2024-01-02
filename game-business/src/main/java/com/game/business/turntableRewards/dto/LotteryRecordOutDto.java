package com.game.business.turntableRewards.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author 13676
 * @date 2024/1/2
 */
@Data
public class LotteryRecordOutDto {

    @ApiModelProperty(value = "摇奖时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lotteryTime;


    @ApiModelProperty(value = "中奖金额")
    private BigDecimal requiredAmount;

    @ApiModelProperty(value = "i.摇奖 2.提现")
    private Integer lotteryType;
}
