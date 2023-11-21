package com.game.business.exchange.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lw
 * @date 2023-11-20
 */
@Data
public class ExchangeInDto {
    @ApiModelProperty("礼包码")
    private String giftPackageCode;
}
