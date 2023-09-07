package com.game.business.dto.in;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author Yu
 * date 2023-04-06 23:24
 * Version 1.0
 * @ClassName BindWithdrawPasswordInDto
 * @Description TODO
 */
@Data
public class ChangeWithdrawPasswordInDto {
    @NotBlank
    String oldWithdrawPassword;//旧提现密码
    @NotBlank
    String newWithdrawPassword;//新提现密码
    @NotBlank
    String confirmPassword;//确认提现密码
}
