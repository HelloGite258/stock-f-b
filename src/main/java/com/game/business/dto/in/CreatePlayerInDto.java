package com.game.business.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CreatePlayerInDto {

    @ApiModelProperty(value = "玩家账号")
    @NotBlank
    String account;

    @ApiModelProperty(value = "钱包地址")
    @NotBlank
    String walletAddress;

    @ApiModelProperty(value = "邮箱地址")
    @NotBlank
    String mailAddress;

    @ApiModelProperty(value = "玩家明文密码")
    @NotBlank
    String password;

    @ApiModelProperty(value = "玩家明文确认密码")
    @NotBlank
    String confirmPassword;

    @ApiModelProperty(value = "推广码")
    String referralCode;

}
