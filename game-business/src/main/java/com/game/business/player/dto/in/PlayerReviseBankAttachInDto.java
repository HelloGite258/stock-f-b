package com.game.business.player.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author 13676
 * @date 2024/7/9
 */
@Data
public class PlayerReviseBankAttachInDto extends PlayerAddBankAttachInDto {
    @ApiModelProperty("银行卡ID")
    @NotBlank
    private Long id;
}
