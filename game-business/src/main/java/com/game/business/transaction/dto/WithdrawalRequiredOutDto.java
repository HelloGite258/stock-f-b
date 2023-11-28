package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawalRequiredOutDto {

    /**
     * 打码要求总量
     */
/*    @ApiModelProperty(value = "打码要求总量")
    private BigDecimal total;
    *//**
     * 打码要求剩余量
     *//*
    @ApiModelProperty(value = "打码要求剩余量")
    private BigDecimal remainder;*/
    /**
     * 提现金额最低
     */
    @ApiModelProperty(value = "提现金额最低")
    private BigDecimal withdrawalMin;
    /**
     * 提现金额最高
     */
    @ApiModelProperty(value = "提现金额最高")
    private BigDecimal withdrawalMax;
    /**
     * 提现限制开始时间
     */
    @ApiModelProperty(value = "提现限制开始时间")
    private String withdrawalStartTime;
    /**
     * 充值最小额度
     */
    @ApiModelProperty(value = "充值最小额度")
    private BigDecimal depositMin;
    /**
     * 充值最大额度
     */
    @ApiModelProperty(value = "充值最大额度")
    private BigDecimal depositMax;
    /**
     * 提现限制结束时间
     */
    @ApiModelProperty(value = "提现限制结束时间")
    private String withdrawalEndTime;
    /**
     * 提现免费额度
     */
    @ApiModelProperty(value = "提现免费额度")
    private BigDecimal freeWithdrawalFee;
}
