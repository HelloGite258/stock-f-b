package com.game.business.exchange.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ExchangeInDto {
    @NotBlank(message = "Code is empty!")
    @ApiModelProperty("礼包码")
    private String giftPackageCode;
}
