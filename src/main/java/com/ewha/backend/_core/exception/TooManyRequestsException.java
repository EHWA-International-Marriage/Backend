package com.ewha.backend._core.exception;

import org.springframework.http.HttpStatus;

public class TooManyRequestsException extends ApiException {

    public static final String MESSAGE = "요청이 너무 많습니다. 잠시 후 다시 시도해주세요.";

    public TooManyRequestsException() {
        super(HttpStatus.TOO_MANY_REQUESTS, MESSAGE);
    }
}
