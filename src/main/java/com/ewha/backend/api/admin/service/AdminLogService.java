package com.ewha.backend.api.admin.service;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.admin.AdminLog;
import com.ewha.backend.entity.admin.repository.AdminLogRepository;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminLogService {

    private final AdminLogRepository adminLogRepository;
    private final UserRepository     userRepository;
    private final HttpServletRequest request;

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
