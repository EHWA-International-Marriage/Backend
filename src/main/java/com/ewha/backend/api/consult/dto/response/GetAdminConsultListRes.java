package com.ewha.backend.api.consult.dto.response;

import java.time.Instant;

import com.ewha.backend._core.util.MaskingUtils;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.ConsultStatus;

/**
 * 관리자 목록. 연락처는 가린다.
 */
public record GetAdminConsultListRes(
        long id,
        String name,
        String phone,
        Country country,
        ConsultStatus status,
        Instant createdAt
) {

    public static GetAdminConsultListRes from(Consult consult) {
        return new GetAdminConsultListRes(
                consult.getId(),
                consult.getName(),
                MaskingUtils.phone(consult.getPhone()),
                consult.getCountry(),
                consult.getStatus(),
                consult.getCreatedAt()
        );
    }
}
