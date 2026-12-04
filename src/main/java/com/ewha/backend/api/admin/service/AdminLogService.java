package com.ewha.backend.api.admin.service;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend.api.admin.dto.response.GetAdminLogRes;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.admin.AdminLog;
import com.ewha.backend.entity.admin.repository.AdminLogQueryRepository;
import com.ewha.backend.entity.admin.repository.AdminLogRepository;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminLogService {

    private final AdminLogRepository      adminLogRepository;
    private final UserRepository          userRepository;
    private final AdminLogQueryRepository adminLogQueryRepository;
    private final HttpServletRequest      request;

    public Page<GetAdminLogRes> searchLogs(Long userId, AdminAction action, Pageable pageable) {
        return adminLogQueryRepository.search(userId, action, pageable).map(GetAdminLogRes::from);
    }

    @Transactional
    public void record(AdminAction action, long targetId) {
        adminLogRepository
                .save(
                        AdminLog
                                .of(
                                        userRepository.getReferenceById(JwtAuthentication.getUserId()),
                                        action,
                                        targetId,
                                        request.getRemoteAddr()
                                )
                );
    }
}
