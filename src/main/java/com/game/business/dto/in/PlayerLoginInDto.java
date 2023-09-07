package com.game.business.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 16:40
 */
@Data
public class PlayerLoginInDto {

    @ApiModelProperty(value = "账户")
    @NotBlank
    String account;

    @ApiModelProperty(value = "密码")
    @NotBlank
    String password;

}
