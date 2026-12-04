package com.ewha.backend.api.user.dto.request;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.ewha.backend._core.constraint.ValidLoginId;
import com.ewha.backend._core.constraint.ValidNationality;
import com.ewha.backend._core.constraint.ValidPassword;
import com.ewha.backend._core.constraint.ValidPhone;
import com.ewha.backend.entity.user.TermsType;

/**
 * @param agreements 동의한 약관 목록
 */
public record PostUserReq(
        @ValidLoginId String loginId,
        @ValidPassword String password,
        @NotNull(message = "비밀번호 확인을 입력해주세요.") String passwordConfirm,
        @NotBlank(message = "이름을 입력해주세요.") @Size(max = 50, message = "50자 이하로 입력해주세요.") String name,
        @NotNull(message = "휴대폰 번호를 입력해주세요.") @ValidPhone String phone,
        @NotBlank(message = "이메일을 입력해주세요.") @Email(message = "이메일 형식이 올바르지 않습니다.") @Size(
                max = 254, message = "254자 이하로 입력해주세요."
        ) String email,
        @NotNull(message = "국적을 선택해주세요.") @ValidNationality String nationality,
        @NotNull(message = "약관에 동의해주세요.") Set<TermsType> agreements,
        String turnstileToken
) {

    // 비밀번호·연락처가 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "PostUserReq[]";
    }
}
