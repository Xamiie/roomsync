package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class ValidationException extends BaseAppException {
    public ValidationException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
