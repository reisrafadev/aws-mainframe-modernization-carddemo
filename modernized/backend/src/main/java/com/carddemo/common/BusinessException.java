package com.carddemo.common;

import org.springframework.http.HttpStatus;

/**
 * Carries a CICS screen error message (the legacy WS-MESSAGE / WS-RETURN-MSG text)
 * together with the field that would have received the cursor (MOVE -1 TO xxxL).
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String field;

    public BusinessException(HttpStatus status, String message, String field) {
        super(message);
        this.status = status;
        this.field = field;
    }

    public static BusinessException badRequest(String message, String field) {
        return new BusinessException(HttpStatus.BAD_REQUEST, message, field);
    }

    public static BusinessException badRequest(String message) {
        return badRequest(message, null);
    }

    public static BusinessException notFound(String message, String field) {
        return new BusinessException(HttpStatus.NOT_FOUND, message, field);
    }

    public static BusinessException conflict(String message) {
        return new BusinessException(HttpStatus.CONFLICT, message, null);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getField() {
        return field;
    }
}
