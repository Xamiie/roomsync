package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class SystemException extends BaseAppException {
    public SystemException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
