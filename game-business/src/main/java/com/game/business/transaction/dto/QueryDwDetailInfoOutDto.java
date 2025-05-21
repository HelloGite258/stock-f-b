package com.game.business.transaction.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;
import org.jeecg.modules.system.entity.brazil.BrazilVirtualExchangeLogInfo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Yu
 * date 2023-10-16 14:26
 * Version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryDwDetailInfoOutDto {
    Long id;
    Long agentId;
    Long workerId;
    @ApiModelProperty(value = "交易id")
    String txid;
    @ApiModelProperty(value = "订单时间")
    //@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    Date orderTime;
    @ApiModelProperty(value = "订单时间-yyyy-MM-dd HH:mm:ss字符格式")
    String orderTimeStr;
    @ApiModelProperty(value = "交易渠道")
    String channelType;
    @ApiModelProperty(value = "交易类型 1存款、2提现")
    Integer orderType;
    @ApiModelProperty(value = "操作金额")
    BigDecimal opAmount;//操作金额
    @ApiModelProperty(value = "操作虚拟货币金额")
    BigDecimal opRealAmount;//操作金额

    @ApiModelProperty("兑换手续费")
    BigDecimal exchangeFee;
    @ApiModelProperty("扣减手续费%")
    BigDecimal exchangeDeductionFee;

    @ApiModelProperty(value = "订单状态 0进行中 1通过 2拒绝 3失效 4异常")
    Integer orderStatus;
    @ApiModelProperty(value = "币种")
    String currency;

    // 以下为银行转账参数
    @ApiModelProperty(value = "收款银行")
    String targetSourceBank;
    @ApiModelProperty(value = "收款银行账号")
    String targetSourceBankAccountNum;
    @ApiModelProperty(value = "收款银行账号持有人姓名")
    String targetSourceBankAccountName;

    @ApiModelProperty(value = "打款银行")
    String opSourceBank;
    @ApiModelProperty(value = "打款银行账号")
    String opSourceBankAccountNum;
    @ApiModelProperty(value = "打款银行账号持有人姓名")
    String opSourceBankAccountName;

    // 以下为虚拟货币转账参数
    @ApiModelProperty(value = "收款地址")
    String targetSourceAddress;
    @ApiModelProperty(value = "打款地址")
    String opSourceAddress;

    @ApiModelProperty(value = "第三方订单号")
    String thirdOrderNo;

    @ApiModelProperty(value = "付款二维码地址")
    String codeUrl;

    @ApiModelProperty(value = "二维码")
    String qrCode;

    @ApiModelProperty(value = "玩家账号")
    String playerAccount;

    @ApiModelProperty(value = "是否参与投资理财")
    Boolean isInvestment;

    public QueryDwDetailInfoOutDto(BrazilTranscationLogInfo data) {
        this.setId(data.getId());
        this.setTxid(data.getTransactionId());
        this.setOrderTime(data.getOperateTime());
        this.setChannelType(data.getChannelType());
        this.setOrderType(data.getOrderType());
        this.setOpAmount(data.getOperateAmount());
        this.setOrderStatus(data.getOperateStatus());
        this.setCurrency(data.getCurrency());
        this.setTargetSourceBank(data.getTargetSourceBank());
        this.setTargetSourceBankAccountNum(data.getTargetSourceBankAccountNum());
        this.setTargetSourceBankAccountName(data.getTargetSourceBankAccountName());
        this.setOpSourceBank(data.getOperateSourceBank());
        this.setOpSourceBankAccountNum(data.getOperateSourceBankAccountNum());
        this.setOpSourceBankAccountName(data.getOperateSourceBankAccountName());
        this.setExchangeFee(data.getExchangeFee());
        this.setExchangeDeductionFee(data.getExchangeDeductionFee());
        this.setPlayerAccount(data.getPlayerAccount());
        this.setThirdOrderNo(data.getThirdTransactionId());
        this.setCodeUrl(data.getThirdTransactionUrl());
        this.setIsInvestment(data.getIsInvestment());
    }

    public QueryDwDetailInfoOutDto(BrazilVirtualExchangeLogInfo data) {
        this.setTxid(data.getTransactionId());
        this.setOrderTime(data.getOperateTime());
        this.setChannelType("USDT");
        this.setOrderType(data.getOrderType());
        this.setOpAmount(data.getOperateAmount());
        this.setOrderStatus(data.getOperateStatus());
        this.setCurrency(data.getCurrencyOut());
        this.setTargetSourceAddress(data.getTargetSourceAddress());
        this.setOpSourceAddress(data.getOperateSourceAddress());
        this.setExchangeFee(data.getExchangeFee());
        this.setExchangeDeductionFee(data.getExchangeFeeRate());
        this.setPlayerAccount(data.getPlayerAccount());
        this.setThirdOrderNo(data.getThirdTransactionId());
        this.setIsInvestment(data.getIsInvestment());
    }
}
