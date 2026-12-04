package com.ewha.backend.api.user.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DeleteMeReq(@NotBlank(message = "비밀번호를 입력해주세요.") String password) {

    // 비밀번호가 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "DeleteMeReq[]";
    }
}
