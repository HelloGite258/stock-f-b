package com.game.err;

/**
 * 用户未登录异常
 *
 * @author Guijing
 */
public class NoLoginException extends RuntimeException {

    public NoLoginException(String message) {
        super(message);
    }

}
