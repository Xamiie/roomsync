package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class PaymentException extends BaseAppException {
    public PaymentException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
