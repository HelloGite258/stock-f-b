package com.game.business.transaction.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Yu
 * date 2023-10-16 10:38
 * Version 1.0
 * @ClassName QueryTranscationCoinLogOutDto
 * @Description TODO
 */
@Data
public class QueryTranscationCoinLogOutDto {
    Integer opType;//交易类型 1存款、2提现
    Date opTime;//操作时间
    BigDecimal opAmount;//操作金额
    String txid;//交易id
}
