package com.ewha.backend._core.infrastructure.client;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend._core.config.properties.TurnstileProperties;
import com.ewha.backend._core.exception.BadRequestException;

class TurnstileClientTest {

    @Test
    @DisplayName("확인에 성공하면 통과")
    void success() {
        TurnstileClient client = client(
                withSuccess("{\"success\":true,\"hostname\":\"example.com\"}", MediaType.APPLICATION_JSON)
        );
        assertThatCode(() -> client.verify("token")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("확인 실패, 서버 오류, 토큰 없음은 400")
    void failure() {
        TurnstileClient rejected = client(withSuccess("{\"success\":false}", MediaType.APPLICATION_JSON));
        assertThatThrownBy(() -> rejected.verify("token")).isInstanceOf(BadRequestException.class);

        TurnstileClient error = client(withServerError());
        assertThatThrownBy(() -> error.verify("token")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> error.verify(null)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("비밀키가 없으면 확인을 건너뛴다")
    void withoutSecret() {
        TurnstileClient client = new TurnstileClient(new TurnstileProperties(""), RestClient.builder());
        assertThatCode(() -> client.verify(null)).doesNotThrowAnyException();
    }

    private static TurnstileClient client(ResponseCreator response) {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(TurnstileClient.VERIFY_URL)).andRespond(response);
        return new TurnstileClient(new TurnstileProperties("secret"), builder);
    }
}
