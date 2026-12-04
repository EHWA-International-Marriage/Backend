package com.ewha.backend.entity.user.exception;

import com.ewha.backend._core.exception.UnauthorizedException;

/**
 * 아이디가 없는 경우와 비밀번호가 틀린 경우를 구분하지 않는다.
 */
public class LoginFailedException extends UnauthorizedException {

    public static final String MESSAGE = "아이디 또는 비밀번호가 올바르지 않습니다.";

    public LoginFailedException() {
        super(MESSAGE);
    }
}
