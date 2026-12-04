package com.ewha.backend.api.user.dto.response;

import java.time.Instant;

import com.ewha.backend._core.util.MaskingUtils;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;

/**
 * 관리자 목록. 연락처는 가린다.
 */
public record GetAdminUserListRes(
        long id,
        String loginId,
        String name,
        String phone,
        String nationality,
        UserStatus status,
        Instant createdAt
) {

    public static GetAdminUserListRes from(User user) {
        return new GetAdminUserListRes(
                user.getId(),
                user.getLoginId(),
                user.getName(),
                MaskingUtils.phone(user.getPhone()),
                user.getNationality(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
