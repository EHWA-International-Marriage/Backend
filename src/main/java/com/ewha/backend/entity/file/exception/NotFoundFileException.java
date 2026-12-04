package com.ewha.backend.entity.file.exception;

import com.ewha.backend._core.exception.NotFoundException;

public class NotFoundFileException extends NotFoundException {

    public NotFoundFileException() {
        super("파일");
    }
}
