package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class WithdrawalInDto {

    @ApiModelProperty(value = "支付类型 BANK 银行 USDT 虚拟货币 PIX")
    @NotNull(message = "Please select payment type!")
    private String channelType;
    // 协议类型
    @ApiModelProperty(value = "协议类型")
    private String virtualProtocolType;
    // 虚拟币币种
    @ApiModelProperty(value = "虚拟币币种")
    private String currencyCode;

    @ApiModelProperty(value = "提现金额")
    @NotNull(message = "Please enter the recharge amount!")
    private BigDecimal withdrawalAmount;

    @ApiModelProperty(value = "玩家账户信息id")
    @NotNull(message = "Please select payment account!")
    private String payId;

    @ApiModelProperty(value = "玩家安全密码")
    @NotNull(message = "Please enter security password!")
    private String securityPassword;

}
