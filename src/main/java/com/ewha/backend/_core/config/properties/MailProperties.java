package com.ewha.backend._core.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param from 보내는 주소. 비어 있으면 메일을 보내지 않는다
 */
@ConfigurationProperties(prefix = "mail")
public record MailProperties(String from) {
}
