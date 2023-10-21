package com.game.enums;

public enum ServiceErrorCode {

    //无效请求
    ERROR1001("1001", "Invaild request!"),
    ;

    public final String errorCode;
    public final String errorMessage;


    private ServiceErrorCode(String errorCode, String errorMessage){
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
    @Override
    public String toString(){
        return this.errorCode;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }
}
