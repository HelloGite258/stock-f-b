package com.game.business.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CreatHashAccountAddressToPlayerInDto {

    @ApiModelProperty("玩家hex密码")
    @NotBlank
    String password;

    @ApiModelProperty("玩家id")
    @NotNull
    Integer playerId;

}
