package com.game.business.player.dto.in;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.game.utils.login.dto.LoginDeviceInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerRegisterInfo;

@EqualsAndHashCode(callSuper = true)
@Data
public class RegisterPlayerInDto extends org.jeecg.modules.system.dto.RegisterPlayerInDto {
    @ApiModelProperty(value = "验证方式 1手机号 2邮箱")
    Integer verificationType;

    @ApiModelProperty(value = "手机验证码")
    String verifyPhoneCode;

    @ApiModelProperty(value = "邮箱验证码")
    String verifiyMailCode;

    @JsonIgnore
    @ApiModelProperty(value = "注册ip-提交请求后set 用于注册校验是否允许同个ip注册")
    String ip;
    /**
     * 注册设备信息
     */
    @ApiModelProperty(value = "注册设备信息")
    BrazilPlayerRegisterInfo deviceInfo;

    LoginDeviceInfo loginDeviceInfo;

    String telegram;
    String facebook;
    String instagram;
    String whatsapp;


    public Integer getVerificationType() {
        return verificationType==null?0:verificationType;
    }
}
