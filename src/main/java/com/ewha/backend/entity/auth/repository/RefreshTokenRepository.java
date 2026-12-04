package com.ewha.backend.entity.auth.repository;

import java.time.Duration;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/**
 * 유효한 refresh 토큰 목록. 토큰 원문은 저장하지 않고 jti만 키로 쓴다.
 * <p>
 * key = {@code refresh:{jti}}, value = {@code {userId}}, TTL = refresh 토큰 남은 수명
 */
@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {

    private static final String KEY_PREFIX = "refresh:";

    private final StringRedisTemplate redisTemplate;

    public void save(String jti, long userId, Duration ttl) {
        redisTemplate.opsForValue().set(KEY_PREFIX + jti, String.valueOf(userId), ttl);
    }

    /**
     * 꺼내는 동시에 삭제한다(GETDEL). 같은 refresh 토큰으로 동시에 재발급을 요청해도 한 번만 성공한다.
     */
    public Optional<Long> consume(String jti) {
        return Optional.ofNullable(redisTemplate.opsForValue().getAndDelete(KEY_PREFIX + jti)).map(Long::valueOf);
    }

    public void delete(String jti) {
        redisTemplate.delete(KEY_PREFIX + jti);
    }
}
