package com.ewha.backend._core.infrastructure.client;

import java.time.Duration;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * 외부 서비스 호출용 클라이언트. 응답이 늦어도 5초까지만 기다린다.
 */
final class RestClients {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private RestClients() {
    }

    static RestClient.Builder builder() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(TIMEOUT);
        factory.setReadTimeout(TIMEOUT);
        return RestClient.builder().requestFactory(factory);
    }
}
