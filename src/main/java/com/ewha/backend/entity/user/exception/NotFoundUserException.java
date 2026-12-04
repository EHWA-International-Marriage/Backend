package com.ewha.backend.entity.user.exception;

import com.ewha.backend._core.exception.NotFoundException;

public class NotFoundUserException extends NotFoundException {

    public NotFoundUserException() {
        super("회원");
    }
}
