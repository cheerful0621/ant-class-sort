package com.ant.exception;

/**
 * 权限异常
 */
public class PermissionsException extends RuntimeException {

    public PermissionsException(String message) {
        super(message);
    }
}
