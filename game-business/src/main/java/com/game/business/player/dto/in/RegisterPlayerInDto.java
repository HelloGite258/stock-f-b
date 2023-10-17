package com.game.business.player.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RegisterPlayerInDto extends org.jeecg.modules.system.dto.RegisterPlayerInDto {
    @ApiModelProperty(value = "验证方式 1手机号 2邮箱")
    Integer verificationType;

    @ApiModelProperty(value = "验证码")
    String verificationCode;
}
