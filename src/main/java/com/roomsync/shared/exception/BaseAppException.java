package com.roomsync.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class BaseAppException extends RuntimeException {
    private final String errorCode;
    private final String userMessage;
    private final HttpStatus httpStatus;

    protected BaseAppException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(userMessage);
        this.errorCode = errorCode;
        this.userMessage = userMessage;
        this.httpStatus = httpStatus;
    }
}
