package com.game.business.player.dto.in;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RegisterPlayerInDto extends org.jeecg.modules.system.dto.RegisterPlayerInDto {
    String verificationCode;
}
