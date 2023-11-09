package com.game.business.player.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author Yu
 * date 2023-10-19 11:10
 * Version 1.0
 */
@Data
public class PlayerAddBankAttachInDto {

    @ApiModelProperty("银行名称")
    @NotBlank
    private String bankName;

    @ApiModelProperty("银行卡号 类型为pix时为CPF")
    @NotBlank
    private String bankCode;

    @ApiModelProperty("渠道")
    @NotBlank
    private String channelType;

    @ApiModelProperty("渠道为pix时需要提供pix")
    private String pix;

    @ApiModelProperty("持卡人姓名")
    @NotBlank
    private String realName;

    @ApiModelProperty("开户行地址")
    private String bankAddress;
}
