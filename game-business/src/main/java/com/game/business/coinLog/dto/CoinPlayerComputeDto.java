package com.game.business.coinLog.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CoinPlayerComputeDto {
    /**
     * 有效数量
     */
    @ApiModelProperty("有效数量")
    Integer count;
    /**
     * 有效总量
     */
    @ApiModelProperty("有效总量")
    BigDecimal sum;
    /**
     * 有效充值
     */
    @ApiModelProperty("有效充值")
    BigDecimal depositAmount;
}
