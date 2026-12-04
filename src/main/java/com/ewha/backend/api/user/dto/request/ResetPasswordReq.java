package com.ewha.backend.api.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.ewha.backend._core.constraint.ValidPassword;

public record ResetPasswordReq(
        @NotBlank(message = "재설정 링크가 올바르지 않습니다.") String token,
        @ValidPassword String password,
        @NotNull(message = "비밀번호 확인을 입력해주세요.") String passwordConfirm
) {

    // 개인정보·비밀번호·토큰이 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "ResetPasswordReq[]";
    }
}
