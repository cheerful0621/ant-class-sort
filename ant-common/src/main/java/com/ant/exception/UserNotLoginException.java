package com.ant.exception;

/**
 * <p>
 * 用户未登录异常
 * </p>
 *
 * @author ant
 * @since 2023/1/31 23:05
 **/
public class UserNotLoginException extends RuntimeException {

    public UserNotLoginException() {
    }

    public UserNotLoginException(String msg) {
        super(msg);
    }

}
