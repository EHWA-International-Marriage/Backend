package com.ewha.backend.api.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.ewha.backend._core.constraint.ValidPassword;

public record UpdatePasswordReq(
        @NotBlank(message = "현재 비밀번호를 입력해주세요.") String currentPassword,
        @ValidPassword String password,
        @NotNull(message = "비밀번호 확인을 입력해주세요.") String passwordConfirm
) {

    // 비밀번호가 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "UpdatePasswordReq[]";
    }
}
