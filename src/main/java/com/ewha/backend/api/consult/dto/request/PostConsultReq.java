package com.ewha.backend.api.consult.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.ewha.backend._core.constraint.ValidPhone;
import com.ewha.backend.entity._common.Country;

public record PostConsultReq(
        @NotBlank(message = "이름을 입력해주세요.") @Size(max = 50, message = "50자 이하로 입력해주세요.") String name,
        @NotNull(message = "휴대폰 번호를 입력해주세요.") @ValidPhone String phone,
        @NotNull(message = "희망 국가를 선택해주세요.") Country country,
        @NotBlank(message = "상담 내용을 입력해주세요.") @Size(max = 2000, message = "2000자 이하로 입력해주세요.") String content,
        @NotNull(message = "개인정보 수집에 동의해주세요.") @AssertTrue(message = "개인정보 수집에 동의해주세요.") Boolean privacyAgreed,
        String turnstileToken
) {

    // 이름·연락처·상담 내용이 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "PostConsultReq[]";
    }
}
