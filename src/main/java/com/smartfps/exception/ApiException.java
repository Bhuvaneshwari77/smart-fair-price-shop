package com.smartfps.exception;

import org.springframework.http.HttpStatus;

/** Throw this anywhere to send a clean error message to the browser. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
