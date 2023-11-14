package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Yu
 * date 2023-10-16 12:54
 * Version 1.0
 */
@Data
public class QueryTranscationDwLogOutDto {
    @ApiModelProperty(value = "交易类型")
    Integer orderType;//交易类型 1存款、2提现 3系统补分 4系统扣分
    @ApiModelProperty(value = "交易方式 1银行转账 2虚拟货币转账(类型为充值提现时有效) 交易类型为转账时 1转入 2转出")
    Integer transferType;//交易方式
    @ApiModelProperty(value = "交易类型为转账时有值-转账的平台")
    String transferSource;//
    @ApiModelProperty(value = "操作时间")
    String opTime;//操作时间
    @ApiModelProperty(value = "操作金额")
    BigDecimal opAmount;//操作金额

    @ApiModelProperty(value = "交易id")
    String txid;//交易id

    //订单状态
    @ApiModelProperty(value = "订单状态 0进行中 1通过 2拒绝 3失效 4异常 5异常")
    Integer orderStatus;

    @ApiModelProperty(value = "渠道类型")
    String channelType;
}
