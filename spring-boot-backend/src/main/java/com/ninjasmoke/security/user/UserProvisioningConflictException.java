package com.ninjasmoke.security.user;

public class UserProvisioningConflictException extends RuntimeException {

    public UserProvisioningConflictException(String message) {
        super(message);
    }

    public UserProvisioningConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}