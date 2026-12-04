package com.ewha.backend._core.infrastructure.redis;

import java.time.Duration;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import com.ewha.backend._core.exception.TooManyRequestsException;

/**
 * 정해진 시간 동안의 요청 횟수를 제한한다.
 */
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private static final String KEY_PREFIX = "rate-limit:";

    // 횟수 증가와 만료 설정을 한 번에 처리해, 만료 없는 키가 남지 않게 한다
    private static final RedisScript<Long> INCREMENT = new DefaultRedisScript<>("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then redis.call('PEXPIRE', KEYS[1], ARGV[1]) end
            return count
            """, Long.class);

    private final StringRedisTemplate redisTemplate;

    /**
     * 횟수를 1 늘리고, limit을 넘으면 429.
     */
    public void acquire(String key, int limit, Duration window) {
        Long count = redisTemplate.execute(INCREMENT, List.of(KEY_PREFIX + key), String.valueOf(window.toMillis()));
        if (count > limit) {
            throw new TooManyRequestsException();
        }
    }

    public void reset(String key) {
        redisTemplate.delete(KEY_PREFIX + key);
    }
}
