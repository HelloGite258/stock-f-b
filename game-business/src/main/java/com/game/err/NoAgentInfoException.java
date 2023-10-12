package com.game.err;

/**
 * 用户未登录异常
 *
 * @author Guijing
 */
public class NoAgentInfoException extends RuntimeException {

    public NoAgentInfoException(String message) {
        super(message);
    }

}
