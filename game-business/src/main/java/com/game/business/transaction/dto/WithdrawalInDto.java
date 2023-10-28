package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawalInDto {

    @ApiModelProperty(value = "提现类型 1银行转账 2虚拟货币")
    private Integer withdrawalType;

    @ApiModelProperty(value = "提现金额")
    private BigDecimal withdrawalAmount;

    @ApiModelProperty(value = "玩家账户信息id")
    private String payId;

    @ApiModelProperty(value = "玩家安全密码")
    private String securityPassword;

}
