package com.game.business.player.dto.in;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author Yu
 * date 2023-10-26 16:52
 * Version 1.0
 * @ClassName ChangePwdInDto
 * @Description TODO
 */
@Data
public class ChangePwdInDto {
    @NotBlank
    String oldPassword;
    @NotBlank
    String newPassword;
}
