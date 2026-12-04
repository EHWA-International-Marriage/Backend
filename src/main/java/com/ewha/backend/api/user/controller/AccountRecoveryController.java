package com.ewha.backend.api.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend.api.user.dto.request.FindLoginIdReq;
import com.ewha.backend.api.user.dto.request.RequestPasswordResetReq;
import com.ewha.backend.api.user.dto.request.ResetPasswordReq;
import com.ewha.backend.api.user.service.AccountRecoveryService;

@RestController
@RequiredArgsConstructor
public class AccountRecoveryController {

    private final AccountRecoveryService accountRecoveryService;

    // 아이디 찾기 (이메일 발송)
    @PostMapping("/login-id-reminders")
    public ResponseEntity<CommonResult> sendLoginId(
            @RequestBody @Valid FindLoginIdReq req,
            HttpServletRequest request
    ) {
        accountRecoveryService.sendLoginId(req, request.getRemoteAddr());
        return ApiResponse.ok();
    }

    // 비밀번호 재설정 메일 요청
    @PostMapping("/password-resets")
    public ResponseEntity<CommonResult> sendPasswordReset(
            @RequestBody @Valid RequestPasswordResetReq req,
            HttpServletRequest request
    ) {
        accountRecoveryService.sendPasswordReset(req, request.getRemoteAddr());
        return ApiResponse.ok();
    }

    // 새 비밀번호 저장 (모든 기기에서 로그아웃)
    @PatchMapping("/password-resets")
    public ResponseEntity<CommonResult> resetPassword(@RequestBody @Valid ResetPasswordReq req) {
        accountRecoveryService.resetPassword(req);
        return ApiResponse.ok();
    }
}
