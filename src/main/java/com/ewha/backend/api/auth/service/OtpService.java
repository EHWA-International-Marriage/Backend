package com.ewha.backend.api.auth.service;

import java.time.Duration;
import java.util.OptionalLong;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend._core.exception.ForbiddenException;
import com.ewha.backend._core.exception.UnauthorizedException;
import com.ewha.backend._core.infrastructure.redis.RateLimiter;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.auth.dto.request.ConfirmOtpReq;
import com.ewha.backend.api.auth.dto.response.CreateOtpRes;
import com.ewha.backend.entity.auth.repository.OtpRepository;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.repository.UserRepository;

/**
 * 관리자 2단계 인증.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OtpService {

    public static final String REQUIRED_MESSAGE = "인증 코드를 입력해주세요.";
    public static final String INVALID_MESSAGE  = "인증 코드가 올바르지 않습니다.";

    private static final String   URI_FORMAT   = "otpauth://totp/EWHA:%s?secret=%s&issuer=EWHA";
    private static final int      MAX_FAILURES = 5;
    private static final Duration LOCK         = Duration.ofMinutes(10);

    private final UserRepository userRepository;
    private final OtpRepository  otpRepository;
    private final TotpProvider   totpProvider;
    private final TokenService   tokenService;
    private final RateLimiter    rateLimiter;

    /**
     * 인증 앱에 등록할 키를 만든다. 코드를 확인하기 전까지는 적용되지 않는다.
     */
    public CreateOtpRes createOtp() {
        User user = getAdminWithoutOtp();
        String secret = totpProvider.createSecret();
        otpRepository.saveSetup(user.getId(), secret);
        return new CreateOtpRes(secret, URI_FORMAT.formatted(user.getLoginId(), secret));
    }

    /**
     * 코드가 맞으면 2단계 인증을 켜고 로그아웃한다. 다시 로그인하면 관리자 기능을 쓸 수 있다.
     */
    @Transactional
    public void confirmOtp(ConfirmOtpReq req) {
        User user = getAdminWithoutOtp();
        String secret = otpRepository
                .findSetup(user.getId())
                .orElseThrow(() -> new BadRequestException("인증 키가 만료되었습니다. 처음부터 다시 설정해주세요."));
        if (!isValid(user.getId(), secret, req.code())) {
            throw new BadRequestException(INVALID_MESSAGE);
        }
        user.enableOtp(secret);
        otpRepository.deleteSetup(user.getId());
        tokenService.revokeAll(user.getId());
    }

    /**
     * 로그인할 때 코드를 확인한다. 2단계 인증을 켜지 않은 회원은 그냥 통과한다.
     */
    public void verify(User user, String code) {
        if (!user.isOtpEnabled()) {
            return;
        }
        if (!StringUtils.hasText(code)) {
            throw new UnauthorizedException(REQUIRED_MESSAGE);
        }
        if (!isValid(user.getId(), user.getOtpSecret(), code)) {
            throw new UnauthorizedException(INVALID_MESSAGE);
        }
    }

    // 여러 IP에서 나눠 대입해도 막히도록 회원별로 횟수를 제한하고, 한 번 쓴 코드는 다시 받지 않는다
    private boolean isValid(long userId, String secret, String code) {
        String limitKey = "otp:" + userId;
        rateLimiter.acquire(limitKey, MAX_FAILURES, LOCK);
        OptionalLong step = totpProvider.findStep(secret, code);
        if (step.isEmpty() || !otpRepository.use(userId, step.getAsLong())) {
            return false;
        }
        rateLimiter.reset(limitKey);
        return true;
    }

    private User getAdminWithoutOtp() {
        User user = userRepository.getById(JwtAuthentication.getUserId());
        if (user.getRole() != Role.ADMIN) {
            throw new ForbiddenException();
        }
        if (user.isOtpEnabled()) {
            throw new BadRequestException("이미 2단계 인증을 설정했습니다.");
        }
        return user;
    }
}
