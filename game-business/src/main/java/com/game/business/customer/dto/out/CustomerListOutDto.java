package com.game.business.customer.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CustomerListOutDto {
    @ApiModelProperty(value = "客服类型")
    private Integer customerType;
    @ApiModelProperty(value = "客服名称")
    private String customerName;
    @ApiModelProperty(value = "客服跳转地址")
    private String customerLink;
}
