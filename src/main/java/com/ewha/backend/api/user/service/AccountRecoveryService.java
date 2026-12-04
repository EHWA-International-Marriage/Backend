package com.ewha.backend.api.user.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.config.properties.SiteProperties;
import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend._core.infrastructure.client.MailClient;
import com.ewha.backend._core.infrastructure.converter.PhoneHasher;
import com.ewha.backend._core.infrastructure.redis.RateLimiter;
import com.ewha.backend.api.auth.service.TokenService;
import com.ewha.backend.api.user.dto.request.FindLoginIdReq;
import com.ewha.backend.api.user.dto.request.RequestPasswordResetReq;
import com.ewha.backend.api.user.dto.request.ResetPasswordReq;
import com.ewha.backend.entity.auth.repository.PasswordResetRepository;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.repository.UserRepository;

/**
 * 아이디 찾기와 비밀번호 재설정. 가입 여부를 알 수 없도록 일치하는 회원이 없어도 똑같이 응답한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountRecoveryService {

    private static final int      MAX_REQUESTS     = 5;
    private static final Duration REQUEST_WINDOW   = Duration.ofHours(1);
    private static final Duration TOKEN_EXPIRATION = Duration.ofMinutes(30);
    private static final int      TOKEN_BYTES      = 32;

    private final UserRepository          userRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final PasswordEncoder         passwordEncoder;
    private final PhoneHasher             phoneHasher;
    private final TokenService            tokenService;
    private final MailClient              mailClient;
    private final RateLimiter             rateLimiter;
    private final SiteProperties          siteProperties;
    private final SecureRandom            secureRandom = new SecureRandom();

    public void sendLoginId(FindLoginIdReq req, String ip) {
        limit(ip);
        userRepository
                .findByPhoneHash(phoneHasher.hash(req.phone().replace("-", "")))
                .filter(user -> user.isActive() && user.getName().equals(req.name()))
                .ifPresent(
                        user -> mailClient
                                .send(
                                        user.getEmail(),
                                        "[이화국제결혼] 아이디 안내",
                                        "회원님의 아이디는 " + user.getLoginId() + " 입니다."
                                )
                );
    }

    public void sendPasswordReset(RequestPasswordResetReq req, String ip) {
        limit(ip);
        userRepository
                .findByLoginId(req.loginId())
                .filter(user -> user.isActive() && user.getEmail().equalsIgnoreCase(req.email()))
                .ifPresent(this::sendPasswordReset);
    }

    @Transactional
    public void resetPassword(ResetPasswordReq req) {
        if (!req.password().equals(req.passwordConfirm())) {
            throw new BadRequestException("비밀번호와 비밀번호 확인이 다릅니다.");
        }
        User user = passwordResetRepository
                .consume(req.token())
                .flatMap(userRepository::findById)
                .filter(User::isActive)
                .orElseThrow(() -> new BadRequestException("재설정 링크가 만료되었거나 올바르지 않습니다."));
        user.changePassword(passwordEncoder.encode(req.password()));
        tokenService.revokeAll(user.getId());
    }

    private void sendPasswordReset(User user) {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        passwordResetRepository.save(token, user.getId(), TOKEN_EXPIRATION);
        // # 뒤의 값은 서버로 전송되지 않아 접속 기록에 토큰이 남지 않는다
        mailClient
                .send(
                        user.getEmail(),
                        "[이화국제결혼] 비밀번호 재설정",
                        "아래 주소에서 30분 안에 새 비밀번호를 입력해주세요.\n\n" + siteProperties
                                .baseUrl() + "/password-reset/#token=" + token + "\n\n직접 요청하지 않았다면 이 메일을 무시해주세요."
                );
    }

    private void limit(String ip) {
        rateLimiter.acquire("account-recovery:" + ip, MAX_REQUESTS, REQUEST_WINDOW);
    }
}
