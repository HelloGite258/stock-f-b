package com.game.business.exchange.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Yu
 * date 2023-10-17 17:37
 * Version 1.0
 * @ClassName QueryExchangeGiftListOutDto
 * @Description TODO
 */
@Data
public class QueryExchangeGiftListOutDto {
    @ApiModelProperty(value = "使用时间")
    Date useTime;
    @ApiModelProperty(value = "礼包金额")
    BigDecimal giftAmount;
}
