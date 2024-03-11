package com.game.business.depositWheel.dto.out;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DepositRecordOutDto {
    @ApiModelProperty(value = "中奖时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime withdrawalTime;

    @ApiModelProperty(value = "中奖金额")
    private BigDecimal withdrawalAmount;

    @ApiModelProperty(value = "中奖账号")
    private String withdrawAccount;
}
