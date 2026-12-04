package com.ewha.backend.api.auth.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.stereotype.Service;

import com.ewha.backend._core.exception.ApiException;
import com.ewha.backend.api.auth.dto.AccessTokenClaims;
import com.ewha.backend.api.auth.dto.IssuedToken;
import com.ewha.backend.api.auth.dto.RefreshTokenClaims;
import com.ewha.backend.api.auth.dto.TokenPair;
import com.ewha.backend.entity.auth.exception.InvalidTokenException;
import com.ewha.backend.entity.auth.repository.AccessTokenBlacklistRepository;
import com.ewha.backend.entity.auth.repository.RefreshTokenRepository;
import com.ewha.backend.entity.auth.repository.UserTokenRepository;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.repository.UserRepository;

/**
 * 토큰 발급·재발급(refresh 회전)·폐기. 로그인·회원 API가 이 서비스를 호출한다.
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtProvider                    jwtProvider;
    private final RefreshTokenRepository         refreshTokenRepository;
    private final AccessTokenBlacklistRepository blacklistRepository;
    private final UserTokenRepository            userTokenRepository;
    private final UserRepository                 userRepository;
    private final Clock                          clock;

    public TokenPair issue(long userId, Role role) {
        IssuedToken accessToken = jwtProvider.createAccessToken(userId, role);
        IssuedToken refreshToken = jwtProvider.createRefreshToken(userId);
        refreshTokenRepository.save(refreshToken.jti(), userId, jwtProvider.getRefreshExpiration());
        userTokenRepository
                .save(
                        userId,
                        accessToken.jti(),
                        accessToken.expiresAt(),
                        refreshToken.jti(),
                        refreshToken.expiresAt(),
                        clock.instant()
                );
        return new TokenPair(accessToken, refreshToken);
    }

    /**
     * refresh 토큰을 한 번 쓰면 폐기하고 새 쌍을 발급한다. 이미 쓴(또는 로그아웃한) refresh 토큰은 401.
     * 역할과 회원 상태는 DB에서 다시 확인한다.
     */
    public TokenPair reissue(String refreshToken) {
        RefreshTokenClaims claims = jwtProvider.parseRefreshToken(refreshToken);
        long userId = refreshTokenRepository.consume(claims.jti()).orElseThrow(InvalidTokenException::new);
        if (userId != claims.userId()) {
            throw new InvalidTokenException();
        }
        User user = userRepository.findById(userId).filter(User::isActive).orElseThrow(InvalidTokenException::new);
        return issue(user.getId(), user.getTokenRole());
    }

    /**
     * access 토큰은 만료 전까지 블랙리스트에 올리고, refresh 토큰은 삭제한다. 이미 만료·위조된 토큰은 무시한다.
     */
    public void revoke(String accessToken, String refreshToken) {
        if (accessToken != null) {
            try {
                AccessTokenClaims claims = jwtProvider.parseAccessToken(accessToken);
                blacklistRepository.add(claims.jti(), Duration.between(clock.instant(), claims.expiresAt()));
            } catch (ApiException ignored) {
                // 만료·위조된 access 토큰은 어차피 인증에 쓸 수 없다
            }
        }
        if (refreshToken != null) {
            try {
                refreshTokenRepository.delete(jwtProvider.parseRefreshToken(refreshToken).jti());
            } catch (ApiException ignored) {
                // 만료·위조된 refresh 토큰은 Redis에도 없거나 곧 사라진다
            }
        }
    }

    /**
     * 모든 기기에서 로그아웃시킨다. 비밀번호 변경·탈퇴·이용 정지 때 호출한다.
     */
    public void revokeAll(long userId) {
        Instant now = clock.instant();
        for (TypedTuple<String> token : userTokenRepository.findAll(userId)) {
            String jti = token.getValue().substring(UserTokenRepository.ACCESS_PREFIX.length());
            if (token.getValue().startsWith(UserTokenRepository.REFRESH_PREFIX)) {
                refreshTokenRepository.delete(jti);
            } else {
                Instant expiresAt = Instant.ofEpochMilli(token.getScore().longValue());
                blacklistRepository.add(jti, Duration.between(now, expiresAt));
            }
        }
        userTokenRepository.deleteAll(userId);
    }
}
