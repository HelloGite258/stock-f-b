package com.game.business.transaction.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author Yu
 * date 2023-10-16 14:54
 * Version 1.0
 * @ClassName QueryDwDetailInfoInDto
 * @Description TODO
 */
@Data
public class QueryDwDetailInfoInDto {

    @ApiModelProperty(value = "交易方式 1银行转账 2虚拟货币转账")
    @NotNull
    Integer transferType;//交易方式

    @ApiModelProperty(value = "交易id")
    @NotBlank
    String txid;
}
