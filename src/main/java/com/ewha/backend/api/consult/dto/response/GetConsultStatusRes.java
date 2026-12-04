package com.ewha.backend.api.consult.dto.response;

import java.time.Instant;

import com.ewha.backend._core.util.MaskingUtils;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.ConsultStatus;

/**
 * 누구나 보는 접수 현황. 이름은 가리고 연락처와 내용은 넣지 않는다.
 */
public record GetConsultStatusRes(
        String name,
        Country country,
        ConsultStatus status,
        Instant createdAt
) {

    public static GetConsultStatusRes from(Consult consult) {
        return new GetConsultStatusRes(
                MaskingUtils.name(consult.getName()),
                consult.getCountry(),
                consult.getStatus(),
                consult.getCreatedAt()
        );
    }
}
