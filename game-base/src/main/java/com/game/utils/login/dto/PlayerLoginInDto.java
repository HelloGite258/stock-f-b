package com.game.utils.login.dto;

import lombok.Data;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 16:40
 */
@Data
public class PlayerLoginInDto {

    String account;

    String password;

    String code;

    String codeId;

    LoginDeviceInfo deviceInfo;

    Boolean isSystemLogin=false;

    String token;

    public LoginDeviceInfo getDeviceInfo() {
        return deviceInfo==null?new LoginDeviceInfo():deviceInfo;
    }
}
