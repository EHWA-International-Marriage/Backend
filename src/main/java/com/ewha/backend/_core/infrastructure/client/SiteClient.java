package com.ewha.backend._core.infrastructure.client;

import java.net.URI;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.ewha.backend._core.config.properties.SiteProperties;

/**
 * 바뀐 주소를 검색엔진(IndexNow)에 알리고 프론트를 다시 빌드한다. 실패해도 로그만 남긴다.
 */
@Slf4j
@Component
@EnableConfigurationProperties(SiteProperties.class)
public class SiteClient {

    static final String INDEX_NOW_URL = "https://api.indexnow.org/indexnow";

    private final SiteProperties properties;
    private final RestClient     restClient;

    @Autowired
    public SiteClient(SiteProperties properties) {
        this(properties, RestClients.builder());
    }

    SiteClient(SiteProperties properties, RestClient.Builder builder) {
        this.properties = properties;
        this.restClient = builder.build();
    }

    public void notifySearchEngines(List<String> paths) {
        if (!StringUtils.hasText(properties.indexNowKey())) {
            return;
        }
        Map<String, Object> body = Map
                .of(
                        "host",
                        URI.create(properties.baseUrl()).getHost(),
                        "key",
                        properties.indexNowKey(),
                        "urlList",
                        paths.stream().map(path -> properties.baseUrl() + path).toList()
                );
        try {
            restClient
                    .post()
                    .uri(INDEX_NOW_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("[IndexNow] 알림 실패: {}", e.getClass().getSimpleName());
        }
    }

    public void rebuildSite() {
        if (!StringUtils.hasText(properties.buildHookUrl())) {
            return;
        }
        try {
            restClient.post().uri(URI.create(properties.buildHookUrl())).retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            // 예외 메시지에는 외부에 알리면 안 되는 빌드 주소가 들어 있다
            log.error("[BuildHook] 호출 실패: {}", e.getClass().getSimpleName());
        }
    }
}
