package com.ewha.backend.api.user.dto.response;

import com.ewha.backend._core.util.MaskingUtils;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;

/**
 * @param phone 가린 휴대폰 번호
 * @param email 가린 이메일
 */
public record GetMeRes(
        long id,
        String loginId,
        String name,
        String phone,
        String email,
        Country country,
        Role role
) {

    public static GetMeRes from(User user) {
        return new GetMeRes(
                user.getId(),
                user.getLoginId(),
                user.getName(),
                MaskingUtils.phone(user.getPhone()),
                MaskingUtils.email(user.getEmail()),
                user.getCountry(),
                user.getRole()
        );
    }
}
