package com.ewha.backend.api.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.ewha.backend._core.constraint.ValidNationality;
import com.ewha.backend._core.constraint.ValidPhone;

/**
 * 보내지 않은(null) 항목은 바꾸지 않는다.
 */
public record UpdateMeReq(
        @Pattern(regexp = ".*\\S.*", message = "이름을 입력해주세요.") @Size(max = 50, message = "50자 이하로 입력해주세요.") String name,
        @ValidPhone String phone,
        @Email(message = "이메일 형식이 올바르지 않습니다.") @Size(min = 1, max = 254, message = "1~254자로 입력해주세요.") String email,
        @ValidNationality String nationality
) {

    // 연락처가 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "UpdateMeReq[]";
    }
}
