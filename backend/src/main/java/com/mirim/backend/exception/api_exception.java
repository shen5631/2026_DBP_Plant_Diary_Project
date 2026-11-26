package com.mirim.backend.exception;

import org.springframework.http.HttpStatus;

// 서비스에서 상태 코드와 메시지를 함께 던지는 예외 (400, 404, 409 ...)
public class api_exception extends RuntimeException {

    private final HttpStatus status;

    public api_exception(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
