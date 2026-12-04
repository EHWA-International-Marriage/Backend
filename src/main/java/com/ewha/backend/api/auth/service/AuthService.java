package com.ewha.backend.api.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ewha.backend._core.exception.ForbiddenException;
import com.ewha.backend.api.auth.dto.TokenPair;
import com.ewha.backend.api.auth.dto.request.LoginReq;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;
import com.ewha.backend.entity.user.exception.LoginFailedException;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService    tokenService;
    private final String          dummyPassword;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyPassword = passwordEncoder.encode("dummy");
    }

    public TokenPair login(LoginReq req) {
        User user = userRepository.findByLoginId(req.loginId()).orElse(null);
        // 없는 아이디도 비밀번호를 비교해, 응답 시간으로 가입 여부를 알 수 없게 한다
        boolean matched = passwordEncoder.matches(req.password(), user == null ? dummyPassword : user.getPassword());
        if (user == null || !matched || user.getStatus() == UserStatus.WITHDRAWN) {
            throw new LoginFailedException();
        }
        if (!user.isActive()) {
            throw new ForbiddenException("이용이 정지된 계정입니다.");
        }
        return tokenService.issue(user.getId(), user.getRole());
    }
}
