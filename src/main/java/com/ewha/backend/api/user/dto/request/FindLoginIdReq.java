package com.ewha.backend.api.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.ewha.backend._core.constraint.ValidPhone;

public record FindLoginIdReq(
        @NotBlank(message = "이름을 입력해주세요.") String name,
        @NotNull(message = "휴대폰 번호를 입력해주세요.") @ValidPhone String phone
) {

    // 개인정보·비밀번호·토큰이 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "FindLoginIdReq[]";
    }
}
