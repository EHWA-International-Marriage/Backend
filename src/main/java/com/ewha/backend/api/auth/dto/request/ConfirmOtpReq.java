package com.ewha.backend.api.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ConfirmOtpReq(@NotBlank(message = "인증 코드를 입력해주세요.") String code) {
}
