package com.game.err;


import com.game.enums.ServiceErrorCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务基本 异常
 */
@Setter
public class ServiceBaseException extends RuntimeException {

    @Getter
    public String errorId;
    public String message;

//    public ServiceBaseException(String msg) {
//        super(msg);
//    }

    public ServiceBaseException(String errorId, String message) {
        this.errorId = errorId;
        this.message = message;
    }

    public ServiceBaseException(ServiceErrorCode errorCode) {
        this.errorId = errorCode.toString();
        this.message = errorCode.getErrorMessage();
    }


    public ServiceBaseException(String message) {
        this.errorId = ServiceErrorCode.ERROR999.errorCode;
        this.message = message;
    }

    public ServiceBaseException(ServiceErrorCode errorCode, String money) {
        this.errorId = errorCode.toString();
        this.message = errorCode.getErrorMessage() + money;
    }

    @Override
    public String getMessage() {
        return message;
    }

}
