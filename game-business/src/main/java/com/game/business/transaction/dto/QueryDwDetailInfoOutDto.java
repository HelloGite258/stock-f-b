package com.game.business.transaction.dto;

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
 * @ClassName QueryDwDetailInfoOutDto
 * @Description TODO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryDwDetailInfoOutDto {
    @ApiModelProperty(value = "交易id")
    String txid;
    @ApiModelProperty(value = "订单时间")
    Date orderTime;
    @ApiModelProperty(value = "交易方式 1银行转账 2虚拟货币转账")
    Integer transferType;//交易方式
    @ApiModelProperty(value = "交易类型")
    Integer orderType;//交易类型 1存款、2提现
    @ApiModelProperty(value = "操作金额")
    BigDecimal opAmount;//操作金额
    @ApiModelProperty(value = "订单状态 0进行中 1通过 2拒绝 3失效 4异常")
    Integer orderStatus;
    @ApiModelProperty(value = "币种")
    String currency;

    //todo 以下为银行转账参数
    @ApiModelProperty(value = "收款银行")
    String targetSourceBank;
    @ApiModelProperty(value = "收款银行账号")
    String targetSourceBankAccountNum;
    @ApiModelProperty(value = "收款银行账号持有人姓名")
    String targetSourceBankAccountName;

    //todo 以下为虚拟货币转账参数
    @ApiModelProperty(value = "收款地址")
    String targetSourceAddress;

    public QueryDwDetailInfoOutDto(BrazilTranscationLogInfo data){
        this.setTxid(data.getTransactionId());
        this.setOrderTime(data.getOperateTime());
        this.setTransferType(1);
        this.setOrderType(data.getOrderType());
        this.setOpAmount(data.getOperateAmount());
        this.setOrderStatus(data.getOperateStatus());
        this.setCurrency(data.getCurrency());
        this.setTargetSourceBank(data.getTargetSourceBank());
        this.setTargetSourceBankAccountNum(data.getTargetSourceBankAccountNum());
        this.setTargetSourceBankAccountName(data.getTargetSourceBankAccountName());
    }
    public QueryDwDetailInfoOutDto(BrazilVirtualExchangeLogInfo data){
        this.setTxid(data.getTransactionId());
        this.setOrderTime(data.getOperateTime());
        this.setTransferType(2);
        this.setOrderType(data.getOrderType());
        this.setOpAmount(data.getOperateAmount());
        this.setOrderStatus(data.getOperateStatus());
        this.setCurrency(data.getCurrencyOut());
        this.setTargetSourceAddress(data.getTargetSourceAddress());
    }
}
