package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class SubscriptionException extends BaseAppException {
    public SubscriptionException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
