package com.game.business.bankInfo.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ChannelInfoOutDto {
    @ApiModelProperty("渠道类型")
    private String channelType;

    @ApiModelProperty("渠道名称")
    private String channelName;

    @ApiModelProperty("渠道图片")
    private String channelImg;

    @ApiModelProperty("是否绑定cpf信息")
    private Boolean bindBankInfo;
}
