package com.game.err;

/**
 * 服务器异常
 *
 * @author Guijing
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }

}
