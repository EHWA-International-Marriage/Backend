package com.ewha.backend.api.user.dto.response;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;

public record GetMeRes(
        long id,
        String loginId,
        String name,
        Country country,
        Role role
) {

    public static GetMeRes from(User user) {
        return new GetMeRes(user.getId(), user.getLoginId(), user.getName(), user.getCountry(), user.getRole());
    }
}
