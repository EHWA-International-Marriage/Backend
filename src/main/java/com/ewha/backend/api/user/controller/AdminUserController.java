package com.ewha.backend.api.user.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend.api.user.dto.request.UpdateUserStatusReq;
import com.ewha.backend.api.user.dto.response.GetAdminUserListRes;
import com.ewha.backend.api.user.dto.response.GetAdminUserRes;
import com.ewha.backend.api.user.service.AdminUserService;
import com.ewha.backend.entity.user.UserStatus;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    // 회원 목록
    @GetMapping
    public ResponseEntity<PageResult<GetAdminUserListRes>> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UserStatus status,
            Pageable pageable
    ) {
        return ApiResponse.ok(adminUserService.searchUsers(keyword, status, pageable));
    }

    // 회원 상세
    @GetMapping("/{id}")
    public ResponseEntity<SingleResult<GetAdminUserRes>> getUser(@PathVariable long id) {
        return ApiResponse.ok(adminUserService.getUser(id));
    }

    // 이용 정지·해제
    @PatchMapping("/{id}/status")
    public ResponseEntity<CommonResult> updateStatus(
            @PathVariable long id,
            @RequestBody @Valid UpdateUserStatusReq req
    ) {
        adminUserService.updateStatus(id, req);
        return ApiResponse.ok();
    }
}
