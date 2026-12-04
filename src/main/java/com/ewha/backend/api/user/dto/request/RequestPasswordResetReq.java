package com.ewha.backend.api.user.dto.request;

import jakarta.validation.constraints.NotBlank;

import com.ewha.backend._core.constraint.ValidLoginId;

public record RequestPasswordResetReq(
        @ValidLoginId String loginId,
        @NotBlank(message = "이메일을 입력해주세요.") String email
) {

    // 개인정보·비밀번호·토큰이 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "RequestPasswordResetReq[]";
    }
}
