package com.ewha.backend._core.infrastructure.client;

import java.time.Duration;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.ewha.backend._core.config.properties.TurnstileProperties;
import com.ewha.backend._core.exception.BadRequestException;

/**
 * Cloudflare Turnstile(자동 입력 방지) 토큰을 확인한다.
 */
@Slf4j
@Component
@EnableConfigurationProperties(TurnstileProperties.class)
public class TurnstileClient {

    static final String VERIFY_URL = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final String     secret;
    private final RestClient restClient;

    @Autowired
    public TurnstileClient(TurnstileProperties properties) {
        this(properties, RestClient.builder().requestFactory(requestFactory()));
    }

    TurnstileClient(TurnstileProperties properties, RestClient.Builder builder) {
        this.secret = properties.secret();
        this.restClient = builder.build();
        if (!StringUtils.hasText(secret)) {
            log.warn("[Turnstile] TURNSTILE_SECRET이 없어 자동 입력 방지 확인을 건너뜁니다.");
        }
    }

    public void verify(String token) {
        if (!StringUtils.hasText(secret)) {
            return;
        }
        if (!StringUtils.hasText(token) || !isValid(token)) {
            throw new BadRequestException("자동 입력 방지 확인에 실패했습니다. 다시 시도해주세요.");
        }
    }

    private boolean isValid(String token) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("secret", secret);
        form.add("response", token);
        try {
            VerifyRes res = restClient
                    .post()
                    .uri(VERIFY_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(VerifyRes.class);
            return res != null && res.success();
        } catch (RestClientException e) {
            log.error("[Turnstile] 확인 요청 실패: {}", e.getClass().getSimpleName());
            return false;
        }
    }

    private static SimpleClientHttpRequestFactory requestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(TIMEOUT);
        factory.setReadTimeout(TIMEOUT);
        return factory;
    }

    record VerifyRes(boolean success) {
    }
}
