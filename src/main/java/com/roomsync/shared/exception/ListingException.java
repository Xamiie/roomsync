package com.roomsync.shared.exception;
import org.springframework.http.HttpStatus;

public class ListingException extends BaseAppException {
    public ListingException(String errorCode, String userMessage, HttpStatus httpStatus) {
        super(errorCode, userMessage, httpStatus);
    }
}
