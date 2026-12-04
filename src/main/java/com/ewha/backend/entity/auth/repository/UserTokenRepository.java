package com.ewha.backend.entity.auth.repository;

import java.time.Instant;
import java.util.Set;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.stereotype.Repository;

/**
 * 회원별로 발급한 토큰의 jti 목록. 모든 기기에서 로그아웃시킬 때 쓴다.
 * <p>
 * key = {@code user-tokens:{userId}}, member = {@code a:{jti}}(access) / {@code r:{jti}}(refresh), score = 만료 시각(밀리초)
 */
@Repository
@RequiredArgsConstructor
public class UserTokenRepository {

    public static final String ACCESS_PREFIX  = "a:";
    public static final String REFRESH_PREFIX = "r:";

    private static final String KEY_PREFIX = "user-tokens:";

    private final StringRedisTemplate redisTemplate;

    public void save(
            long userId,
            String accessJti,
            Instant accessExpiresAt,
            String refreshJti,
            Instant refreshExpiresAt,
            Instant now
    ) {
        String key = KEY_PREFIX + userId;
        redisTemplate.opsForZSet().removeRangeByScore(key, 0, now.toEpochMilli());
        redisTemplate.opsForZSet().add(key, ACCESS_PREFIX + accessJti, accessExpiresAt.toEpochMilli());
        redisTemplate.opsForZSet().add(key, REFRESH_PREFIX + refreshJti, refreshExpiresAt.toEpochMilli());
        redisTemplate.expireAt(key, refreshExpiresAt);
    }

    public Set<TypedTuple<String>> findAll(long userId) {
        return redisTemplate.opsForZSet().rangeWithScores(KEY_PREFIX + userId, 0, -1);
    }

    public void deleteAll(long userId) {
        redisTemplate.delete(KEY_PREFIX + userId);
    }
}
