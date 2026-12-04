package com.ewha.backend._core.infrastructure.client;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend._core.config.properties.SiteProperties;

class SiteClientTest {

    private final RestClient.Builder    builder = RestClient.builder();
    private final MockRestServiceServer server  = MockRestServiceServer.bindTo(builder).build();

    @Test
    @DisplayName("바뀐 주소를 검색엔진에 알리고 프론트를 다시 빌드한다")
    void call() {
        SiteClient client = new SiteClient(
                new SiteProperties("https://example.com", "key", "https://hook.example/1"),
                builder
        );
        server
                .expect(requestTo(SiteClient.INDEX_NOW_URL))
                .andExpect(jsonPath("$.host").value("example.com"))
                .andExpect(jsonPath("$.urlList[0]").value("https://example.com/cases/a/"))
                .andRespond(withSuccess());
        server.expect(requestTo("https://hook.example/1")).andRespond(withServerError());

        client.notifySearchEngines(List.of("/cases/a/"));
        assertThatCode(client::rebuildSite).doesNotThrowAnyException();
        server.verify();
    }

    @Test
    @DisplayName("설정이 없으면 호출하지 않는다")
    void skip() {
        SiteClient client = new SiteClient(new SiteProperties("", "", ""), builder);

        client.notifySearchEngines(List.of("/cases/a/"));
        client.rebuildSite();
        server.verify();
    }
}
