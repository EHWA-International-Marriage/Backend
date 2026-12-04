package com.ewha.backend.api.consult.dto.response;

import java.time.Instant;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.ConsultStatus;

/**
 * 관리자 상세. 연락처를 그대로 보여주므로 조회 기록을 남긴다.
 */
public record GetAdminConsultRes(
        long id,
        String name,
        String phone,
        Country country,
        String content,
        ConsultStatus status,
        String adminMemo,
        Instant createdAt
) {

    public static GetAdminConsultRes from(Consult consult) {
        return new GetAdminConsultRes(
                consult.getId(),
                consult.getName(),
                consult.getPhone(),
                consult.getCountry(),
                consult.getContent(),
                consult.getStatus(),
                consult.getAdminMemo(),
                consult.getCreatedAt()
        );
    }
}
