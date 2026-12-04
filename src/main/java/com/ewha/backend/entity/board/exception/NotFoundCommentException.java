package com.ewha.backend.entity.board.exception;

import com.ewha.backend._core.exception.NotFoundException;

public class NotFoundCommentException extends NotFoundException {

    public NotFoundCommentException() {
        super("댓글");
    }
}
