package com.ewha.backend.entity.auth.repository;

import java.time.Duration;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/**
 * 아직 확인하지 않은 2단계 인증 키와 이미 쓴 코드.
 */
@Repository
@RequiredArgsConstructor
public class OtpRepository {

    private static final String   SETUP_PREFIX = "otp-setup:";
    private static final String   USED_PREFIX  = "otp-used:";
    private static final Duration SETUP_TTL    = Duration.ofMinutes(10);
    private static final Duration USED_TTL     = Duration.ofMinutes(2);

    private final StringRedisTemplate redisTemplate;

    public void saveSetup(long userId, String secret) {
        redisTemplate.opsForValue().set(SETUP_PREFIX + userId, secret, SETUP_TTL);
    }

    public Optional<String> findSetup(long userId) {
        return Optional.ofNullable(redisTemplate.opsForValue().get(SETUP_PREFIX + userId));
    }

    public void deleteSetup(long userId) {
        redisTemplate.delete(SETUP_PREFIX + userId);
    }

    /**
     * 코드를 사용 처리한다. 이미 쓴 코드면 false.
     */
    public boolean use(long userId, long step) {
        return Boolean.TRUE
                .equals(redisTemplate.opsForValue().setIfAbsent(USED_PREFIX + userId + ":" + step, "1", USED_TTL));
    }
}
