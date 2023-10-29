package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class DepositInDto {

    // 支付类型 1 银行 2 虚拟货币
    @ApiModelProperty(value = "支付类型 1 银行 2 虚拟货币")
    @NotNull(message = "Please select payment type!")
    private Integer paymentType;
    // 协议类型
    @ApiModelProperty(value = "协议类型")
    private String virtualProtocolType;
    // 虚拟币币种
    @ApiModelProperty(value = "虚拟币币种")
    private String currencyCode;
    // 支付方式 数据库id
    @ApiModelProperty(value = "玩家账户数据id")
    @NotNull(message = "Please select payment account!")
    private Integer payId;
    // 充值金额
    @ApiModelProperty(value = "充值金额")
    @NotNull(message = "Please enter the recharge amount!")
    private BigDecimal depositAmount;

    @ApiModelProperty(value = "是否参加充值活动-默认为是")
    private Boolean joinCarouse;

}
