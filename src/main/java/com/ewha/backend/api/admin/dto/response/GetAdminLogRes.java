package com.ewha.backend.api.admin.dto.response;

import java.time.Instant;

import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.admin.AdminLog;

/**
 * @param loginId 관리자 아이디
 */
public record GetAdminLogRes(
        long id,
        String loginId,
        AdminAction action,
        long targetId,
        String ip,
        Instant createdAt
) {

    public static GetAdminLogRes from(AdminLog log) {
        return new GetAdminLogRes(
                log.getId(),
                log.getUser().getLoginId(),
                log.getAction(),
                log.getTargetId(),
                log.getIp(),
                log.getCreatedAt()
        );
    }
}
