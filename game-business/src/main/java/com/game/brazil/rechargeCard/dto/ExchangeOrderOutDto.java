package com.game.brazil.rechargeCard.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ExchangeOrderOutDto {
    String orderId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    Date createTime;
    BigDecimal totalPrice;
    String nouseInfo;
}
