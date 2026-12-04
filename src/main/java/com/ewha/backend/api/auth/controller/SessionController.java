package com.ewha.backend.api.auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.exception.UnauthorizedException;
import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.api.auth.dto.request.LoginReq;
import com.ewha.backend.api.auth.service.AuthService;
import com.ewha.backend.api.auth.service.TokenService;

/**
 * access 토큰이 만료된 상태에서도 호출해야 하므로 /auth 아래에 두지 않는다.
 */
@RestController
@RequestMapping(AuthCookieManager.SESSION_PATH)
@RequiredArgsConstructor
public class SessionController {

    private final AuthService       authService;
    private final TokenService      tokenService;
    private final AuthCookieManager authCookieManager;

    // 로그인
    @PostMapping
    public ResponseEntity<CommonResult> login(
            @RequestBody @Valid LoginReq req,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        authCookieManager.addTokens(response, authService.login(req, request.getRemoteAddr()));
        return ApiResponse.ok();
    }

    // 토큰 재발급
    @PostMapping("/refresh")
    public ResponseEntity<CommonResult> refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = authCookieManager.findRefreshToken(request).orElseThrow(UnauthorizedException::new);
        authCookieManager.addTokens(response, tokenService.reissue(refreshToken));
        return ApiResponse.ok();
    }

    // 로그아웃
    @DeleteMapping
    public ResponseEntity<CommonResult> logout(HttpServletRequest request, HttpServletResponse response) {
        tokenService
                .revoke(
                        authCookieManager.findAccessToken(request).orElse(null),
                        authCookieManager.findRefreshToken(request).orElse(null)
                );
        authCookieManager.clearTokens(response);
        return ApiResponse.ok();
    }
}
