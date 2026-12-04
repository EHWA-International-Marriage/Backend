package com.ewha.backend.entity.board.exception;

import com.ewha.backend._core.exception.NotFoundException;

public class NotFoundBoardException extends NotFoundException {

    public NotFoundBoardException() {
        super("게시글");
    }
}
