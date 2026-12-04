package com.ewha.backend.api.consult.dto.response;

import java.time.Instant;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.ConsultStatus;

/**
 * 신청한 회원 본인이 보는 상담 내역.
 */
public record GetMyConsultRes(
        long id,
        Country country,
        String content,
        ConsultStatus status,
        Instant createdAt
) {

    public static GetMyConsultRes from(Consult consult) {
        return new GetMyConsultRes(
                consult.getId(),
                consult.getCountry(),
                consult.getContent(),
                consult.getStatus(),
                consult.getCreatedAt()
        );
    }
}
