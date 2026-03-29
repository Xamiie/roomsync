package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class AuthException extends BaseAppException {
    public AuthException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
