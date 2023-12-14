package com.game.err;


import com.game.enums.ServiceErrorCode;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 业务基本 异常
 */
@Setter
public class ServiceBaseException extends RuntimeException {

    private final static Logger logger = LoggerFactory.getLogger(ErrController.class);

    @Getter
    public String errorId;
    public String message;

    public ServiceBaseException(String msg) {
        super(msg);
    }

    public ServiceBaseException(String errorId, String message) {
        logger.error(errorId + ":" + message);
        this.errorId = errorId;
        this.message = message;
    }

    public ServiceBaseException(ServiceErrorCode errorCode) {
        logger.error(errorCode.toString() + ":" + errorCode.getErrorMessage());
        this.errorId = errorCode.toString();
        this.message = errorCode.getErrorMessage();
    }

    public ServiceBaseException(ServiceErrorCode errorCode, String money) {
        logger.error(errorCode.toString() + ":" + errorCode.getErrorMessage());
        this.errorId = errorCode.toString();
        this.message = errorCode.getErrorMessage() + money;
    }

    @Override
    public String getMessage() {
        return message;
    }

}
