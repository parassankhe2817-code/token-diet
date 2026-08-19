package com.tokendiet.exception;

import org.springframework.http.HttpStatus;

/**
 * Raised when the external LLM API cannot be used (missing key, upstream
 * error, empty response). Mapped to HTTP 502 Bad Gateway by the
 * {@link GlobalExceptionHandler}.
 */
public class LlmException extends ApiException {

    public LlmException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
