package com.ewha.backend.entity.auth.repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/**
 * 비밀번호 재설정 토큰. 토큰 원문 대신 해시를 저장한다.
 * <p>
 * key = {@code password-reset:{토큰의 SHA-256}}, value = {@code {userId}}
 */
@Repository
@RequiredArgsConstructor
public class PasswordResetRepository {

    private static final String KEY_PREFIX = "password-reset:";

    private final StringRedisTemplate redisTemplate;

    public void save(String token, long userId, Duration ttl) {
        redisTemplate.opsForValue().set(key(token), String.valueOf(userId), ttl);
    }

    /**
     * 꺼내는 동시에 삭제해 한 번만 쓸 수 있게 한다.
     */
    public Optional<Long> consume(String token) {
        return Optional.ofNullable(redisTemplate.opsForValue().getAndDelete(key(token))).map(Long::valueOf);
    }

    private static String key(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return KEY_PREFIX + HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
