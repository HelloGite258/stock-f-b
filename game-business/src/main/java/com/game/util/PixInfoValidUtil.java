package com.game.util;

import com.game.business.player.dto.in.PlayerAddBankAttachInDto;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

@Slf4j
public class PixInfoValidUtil {


    public static void pixValid(PlayerAddBankAttachInDto dto){
        String type=dto.getBankName().replace("PIX-","");
        if(type.equals("PHONE")){//长度11位 数字,不能包含区号
            if(!isValidPhoneNum(dto.getPix())||dto.getPix().contains("+")){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1020);
            }
        }else if(type.equals("EMAIL")){
            if(!isValidEmail(dto.getPix())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1091);
            }
        }else if(type.equals("CPF")){
            if(!isValidNum(dto.getPix())){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1092);
            }
        }else{
            throw new ServiceBaseException(ServiceErrorCode.ERROR1023);
        }
        //校验CPF账号
        if(!isValidNum(dto.getBankCode())){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1092);
        }
    }

    public static boolean isValidEmail(String email) {
        if ((email != null) && (!email.isEmpty())) {
            return Pattern.matches("^(\\w+([-.][A-Za-z0-9]+)*){3,18}@\\w+([-.][A-Za-z0-9]+)*\\.\\w+([-.][A-Za-z0-9]+)*$", email);
        }
        return false;
    }



    public static boolean isValidNum(String num) {
        if ((num != null) && (!num.isEmpty())) {
            return Pattern.matches("^\\d{10,11}$", num);
        }
        return false;
    }
    public static boolean isValidPhoneNum(String num) {
        if ((num != null) && (!num.isEmpty())) {
            return Pattern.matches("^\\d{10,11}$", num);
        }
        return false;
    }

}
