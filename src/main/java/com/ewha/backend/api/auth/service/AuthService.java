package com.ewha.backend.api.auth.service;

import java.time.Duration;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ewha.backend._core.exception.ForbiddenException;
import com.ewha.backend._core.infrastructure.redis.RateLimiter;
import com.ewha.backend.api.auth.dto.TokenPair;
import com.ewha.backend.api.auth.dto.request.LoginReq;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;
import com.ewha.backend.entity.user.exception.LoginFailedException;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
public class AuthService {

    private static final int      MAX_LOGIN_FAILURES = 5;
    private static final Duration LOGIN_LOCK         = Duration.ofMinutes(10);

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService    tokenService;
    private final RateLimiter     rateLimiter;
    private final OtpService      otpService;
    private final String          dummyPassword;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            RateLimiter rateLimiter,
            OtpService otpService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.rateLimiter = rateLimiter;
        this.otpService = otpService;
        this.dummyPassword = passwordEncoder.encode("dummy");
    }

    /**
     * 같은 IP에서 같은 아이디로 연속해서 실패하면 잠시 막는다. 성공하면 횟수를 초기화한다.
     */
    public TokenPair login(LoginReq req, String ip) {
        String limitKey = "login:" + req.loginId().toLowerCase(Locale.ROOT) + ":" + ip;
        rateLimiter.acquire(limitKey, MAX_LOGIN_FAILURES, LOGIN_LOCK);

        User user = userRepository.findByLoginId(req.loginId()).orElse(null);
        // 없는 아이디도 비밀번호를 비교해, 응답 시간으로 가입 여부를 알 수 없게 한다
        boolean matched = passwordEncoder.matches(req.password(), user == null ? dummyPassword : user.getPassword());
        if (user == null || !matched || user.getStatus() == UserStatus.WITHDRAWN) {
            throw new LoginFailedException();
        }
        rateLimiter.reset(limitKey);
        if (!user.isActive()) {
            throw new ForbiddenException("이용이 정지된 계정입니다.");
        }
        otpService.verify(user, req.otpCode());
        return tokenService.issue(user.getId(), user.getTokenRole());
    }
}
