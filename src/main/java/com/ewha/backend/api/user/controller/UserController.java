package com.ewha.backend.api.user.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.dto.response.CreateRes;
import com.ewha.backend.api.user.dto.request.PostUserReq;
import com.ewha.backend.api.user.dto.response.GetMeRes;
import com.ewha.backend.api.user.dto.response.LoginIdAvailabilityRes;
import com.ewha.backend.api.user.service.UserService;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 회원가입
    @PostMapping("/users")
    public ResponseEntity<SingleResult<CreateRes>> createUser(@RequestBody @Valid PostUserReq req) {
        return ApiResponse.create(userService.createUser(req));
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
}
