package com.ewha.backend.api.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.dto.response.CreateRes;
import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.api.user.dto.request.DeleteMeReq;
import com.ewha.backend.api.user.dto.request.PostUserReq;
import com.ewha.backend.api.user.dto.request.UpdateMeReq;
import com.ewha.backend.api.user.dto.request.UpdatePasswordReq;
import com.ewha.backend.api.user.dto.response.GetMeRes;
import com.ewha.backend.api.user.dto.response.LoginIdAvailabilityRes;
import com.ewha.backend.api.user.service.UserService;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService       userService;
    private final AuthCookieManager authCookieManager;

    // 회원가입
    @PostMapping("/users")
    public ResponseEntity<SingleResult<CreateRes>> createUser(
            @RequestBody @Valid PostUserReq req,
            HttpServletRequest request
    ) {
        return ApiResponse.create(userService.createUser(req, request.getRemoteAddr()));
    }

    // 아이디 중복 확인
    @GetMapping("/users/login-id-availability")
    public ResponseEntity<SingleResult<LoginIdAvailabilityRes>> getLoginIdAvailability(@RequestParam String loginId) {
        return ApiResponse.ok(userService.getLoginIdAvailability(loginId));
    }

    // 내 정보
    @GetMapping("/auth/me")
    public ResponseEntity<SingleResult<GetMeRes>> getMe() {
        return ApiResponse.ok(userService.getMe());
    }

    // 내 정보 수정
    @PatchMapping("/auth/me")
    public ResponseEntity<CommonResult> updateMe(@RequestBody @Valid UpdateMeReq req) {
        userService.updateMe(req);
        return ApiResponse.ok();
    }

    // 비밀번호 변경 (모든 기기에서 로그아웃)
    @PutMapping("/auth/me/password")
    public ResponseEntity<CommonResult> updatePassword(
            @RequestBody @Valid UpdatePasswordReq req,
            HttpServletResponse response
    ) {
        userService.updatePassword(req);
        authCookieManager.clearTokens(response);
        return ApiResponse.ok();
    }

    // 탈퇴
    @DeleteMapping("/auth/me")
    public ResponseEntity<CommonResult> deleteMe(@RequestBody @Valid DeleteMeReq req, HttpServletResponse response) {
        userService.deleteMe(req);
        authCookieManager.clearTokens(response);
        return ApiResponse.ok();
    }
}
