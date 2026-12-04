package com.ewha.backend.api.admin.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend.api.admin.dto.response.GetAdminLogRes;
import com.ewha.backend.api.admin.service.AdminLogService;
import com.ewha.backend.entity.admin.AdminAction;

@RestController
@RequiredArgsConstructor
public class AdminLogController {

    private final AdminLogService adminLogService;

    // 관리자 행동 기록
    @GetMapping("/admin/logs")
    public ResponseEntity<PageResult<GetAdminLogRes>> searchLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) AdminAction action,
            Pageable pageable
    ) {
        return ApiResponse.ok(adminLogService.searchLogs(userId, action, pageable));
    }
}
