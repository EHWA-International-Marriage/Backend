package com.ewha.backend.entity.showcase.exception;

import com.ewha.backend._core.exception.NotFoundException;

public class NotFoundShowcaseException extends NotFoundException {

    public NotFoundShowcaseException() {
        super("게시글");
    }
}
