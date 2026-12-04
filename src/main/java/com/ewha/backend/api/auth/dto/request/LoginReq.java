package com.ewha.backend.api.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

import com.ewha.backend._core.constraint.ValidLoginId;

/**
 * @param otpCode 2단계 인증을 켠 관리자만 보낸다
 */
public record LoginReq(
        @ValidLoginId String loginId,
        @NotBlank(message = "비밀번호를 입력해주세요.") String password,
        String otpCode
) {

    // 비밀번호가 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "LoginReq[]";
    }
}
