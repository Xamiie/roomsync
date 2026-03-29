package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class UserException extends BaseAppException {
    public UserException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
