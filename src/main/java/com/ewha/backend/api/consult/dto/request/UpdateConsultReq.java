package com.ewha.backend.api.consult.dto.request;

import jakarta.validation.constraints.Size;

import com.ewha.backend.entity.consult.ConsultStatus;

/**
 * 보내지 않은(null) 항목은 바꾸지 않는다.
 */
public record UpdateConsultReq(
        ConsultStatus status,
        @Size(max = 2000, message = "2000자 이하로 입력해주세요.") String adminMemo
) {

    // 메모에 고객 정보가 들어갈 수 있다
    @Override
    public String toString() {
        return "UpdateConsultReq[]";
    }
}
