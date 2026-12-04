package com.ewha.backend.api.user.dto.response;

import java.time.Instant;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;

/**
 * 관리자 상세. 연락처를 그대로 보여주므로 조회 기록을 남긴다.
 */
public record GetAdminUserRes(
        long id,
        String loginId,
        String name,
        String phone,
        String email,
        Country country,
        Role role,
        UserStatus status,
        Instant createdAt
) {

    public static GetAdminUserRes from(User user) {
        return new GetAdminUserRes(
                user.getId(),
                user.getLoginId(),
                user.getName(),
                user.getPhone(),
                user.getEmail(),
                user.getCountry(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
