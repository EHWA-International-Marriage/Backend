package com.ewha.backend._core.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param publicUrl 이미지 주소의 앞부분 (끝에 / 없음)
 * @param accessKey 비어 있으면 서버의 IAM 역할을 쓴다
 */
@ConfigurationProperties(prefix = "s3")
public record S3Properties(
        String bucket,
        String region,
        String publicUrl,
        String accessKey,
        String secretKey
) {
}
