package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Locale;

@Data
public class DepositInDto {

    // 支付类型 BANK 银行 USDT 虚拟货币 PIX
    @ApiModelProperty(value = "支付类型 BANK 银行 USDT 虚拟货币 PIX")
    @NotNull(message = "Please select payment type!")
    private String channelType;
    // 协议类型
    @ApiModelProperty(value = "协议类型")
    private String virtualProtocolType;
    // 虚拟币币种
    @ApiModelProperty(value = "虚拟币币种")
    private String currencyCode;
    // 支付方式 数据库id
    @ApiModelProperty(value = "玩家账户数据id")
    //@NotNull(message = "Please select payment account!")
    private Integer payId;
    // 充值金额
    @ApiModelProperty(value = "充值金额")
    @NotNull(message = "Please enter the recharge amount!")
    private BigDecimal depositAmount;

    @ApiModelProperty(value = "是否参加充值活动-默认为是")
    private Boolean joinCarouse;

    @ApiModelProperty(value = "是否参加充值活动-默认为否")
    private Boolean isInvestment;

    @ApiModelProperty(value = "玩家游玩网站")
    String homeUrl;

    @ApiModelProperty(value = "操作来源")
    Integer operateSource;

    public String getChannelType() {
        return StringUtils.isNotBlank(channelType)?channelType.toUpperCase(Locale.ROOT).replaceAll(" ",""):channelType;
    }
}
