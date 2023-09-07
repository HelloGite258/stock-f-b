package com.game.business.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CreateHashAccountReqDto {
    @ApiModelProperty(value = "创建者账号地址")
    String owner_address;
    @ApiModelProperty(value = "所创建的账户地址, Base58check 格式或 HEX 格式.")
    String account_address;
    @ApiModelProperty(value = "账户地址是否为 Base58check 格式, 默认为 false, 使用 HEX 地址")
    Boolean visible;
    @ApiModelProperty(value = "可选，用于多签名")
    Integer permission_id;
}
