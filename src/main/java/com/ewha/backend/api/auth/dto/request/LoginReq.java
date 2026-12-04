package com.ewha.backend.api.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginReq(
        @NotBlank(message = "아이디를 입력해주세요.") String loginId,
        @NotBlank(message = "비밀번호를 입력해주세요.") String password
) {

    // 비밀번호가 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "LoginReq[]";
    }
}
