package com.game.business.player.dto.in;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author Yu
 * date 2023-10-19 11:10
 * Version 1.0
 * @ClassName PlayerAddVirtualAttachInDto
 * @Description TODO
 */
@Data
public class PlayerAddVirtualAttachInDto {
    @ApiModelProperty(value = "别名，区分玩家的虚拟币账户")
    @NotBlank
    String virtualAccountName;
    @ApiModelProperty(value = "协议类型")
    @NotBlank
    String virtualProtocolType;
    @ApiModelProperty("虚拟账户地址")
    @NotBlank
    private String address;//虚拟账户地址
}
