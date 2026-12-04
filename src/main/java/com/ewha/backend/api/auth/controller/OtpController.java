package com.ewha.backend.api.auth.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.api.auth.dto.request.ConfirmOtpReq;
import com.ewha.backend.api.auth.dto.response.CreateOtpRes;
import com.ewha.backend.api.auth.service.OtpService;

/**
 * 2단계 인증을 설정하기 전의 관리자는 /admin에 접근할 수 없어 /auth 아래에 둔다.
 */
@RestController
@RequestMapping("/auth/otp")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService        otpService;
    private final AuthCookieManager authCookieManager;

    // 2단계 인증 키 발급
    @PostMapping
    public ResponseEntity<SingleResult<CreateOtpRes>> createOtp() {
        return ApiResponse.create(otpService.createOtp());
    }

    // 코드 확인 후 2단계 인증 켜기 (다시 로그인 필요)
    @PutMapping
    public ResponseEntity<CommonResult> confirmOtp(
            @RequestBody @Valid ConfirmOtpReq req,
            HttpServletResponse response
    ) {
        otpService.confirmOtp(req);
        authCookieManager.clearTokens(response);
        return ApiResponse.ok();
    }
}
