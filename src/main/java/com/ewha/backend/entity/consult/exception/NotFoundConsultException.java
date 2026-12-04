package com.ewha.backend.entity.consult.exception;

import com.ewha.backend._core.exception.NotFoundException;

public class NotFoundConsultException extends NotFoundException {

    public NotFoundConsultException() {
        super("상담 내역");
    }
}
