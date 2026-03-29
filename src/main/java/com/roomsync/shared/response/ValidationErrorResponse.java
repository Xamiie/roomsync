package com.roomsync.shared.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
public class ValidationErrorResponse extends ErrorResponse {
    private final List<FieldError> errors;

    @Builder(builderMethodName = "validationBuilder")
    public ValidationErrorResponse(int status, String error, String code, String message, String traceId, String details, List<FieldError> errors) {
        super(Instant.now(), status, error, code, message, traceId, details);
        this.errors = errors;
    }

    @Getter
    @Builder
    public static class FieldError {
        private final String field;
        private final String message;
    }
}
