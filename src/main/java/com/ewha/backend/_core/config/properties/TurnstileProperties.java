package com.ewha.backend._core.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param secret 비어 있으면 자동 입력 방지 확인을 건너뛴다 (로컬 개발용)
 */
@ConfigurationProperties(prefix = "turnstile")
public record TurnstileProperties(String secret) {
}
