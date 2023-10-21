package com.game.err;


import com.game.enums.ServiceErrorCode;

/**
 * @ClassName PGAuthException
 * @Description TODO
 * @Author xiaohj
 * @Date 2021/10/22 13:18
 * Version 1.0
 */
public class ServiceBaseException extends RuntimeException{

    public String errorId;
    public String message;

    public ServiceBaseException(String msg){
        super(msg);
    }

    public ServiceBaseException(String errorId, String message){
        this.errorId = errorId;
        this.message = message;
    }

    public ServiceBaseException(ServiceErrorCode errorCode){
        this.errorId = errorCode.toString();
        this.message = errorCode.getErrorMessage();
    }

    public String getErrorId() {
        return errorId;
    }

    public void setErrorId(String errorId) {
        this.errorId = errorId;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
