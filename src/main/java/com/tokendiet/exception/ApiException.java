package com.tokendiet.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception carrying an HTTP status so the controller advice can map
 * business errors to API responses uniformly.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
