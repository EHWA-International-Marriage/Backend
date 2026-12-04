package com.ewha.backend._core.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 프론트 사이트 정보.
 *
 * @param baseUrl      프론트 주소 (끝에 / 없음)
 * @param indexNowKey  비어 있으면 검색엔진에 알리지 않는다
 * @param buildHookUrl 비어 있으면 프론트를 다시 빌드하지 않는다
 */
@ConfigurationProperties(prefix = "site")
public record SiteProperties(
        String baseUrl,
        String indexNowKey,
        String buildHookUrl
) {
}
