package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class GeoException extends BaseAppException {
    public GeoException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
