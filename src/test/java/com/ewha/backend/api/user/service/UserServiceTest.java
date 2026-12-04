package com.ewha.backend.api.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend._core.infrastructure.client.TurnstileClient;
import com.ewha.backend.api.user.dto.request.PostUserReq;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.TermsType;
import com.zaxxer.hikari.HikariDataSource;

@SpringBootTest
@ActiveProfiles("test")
class UserServiceTest {

    @MockitoBean
    TurnstileClient turnstileClient;

    @Autowired
    UserService userService;

    @Autowired
    DataSource dataSource;

    @Test
    @DisplayName("자동 입력 방지 응답을 기다리는 동안 DB 연결을 쓰지 않는다")
    void verifyWithoutConnection() throws Exception {
        HikariDataSource hikari = dataSource.unwrap(HikariDataSource.class);
        AtomicInteger activeConnections = new AtomicInteger(-1);
        doAnswer(invocation -> {
            activeConnections.set(hikari.getHikariPoolMXBean().getActiveConnections());
            throw new BadRequestException("확인 실패");
        }).when(turnstileClient).verify(any());
        PostUserReq req = new PostUserReq(
                "spam_user",
                "password1!",
                "password1!",
                "홍길동",
                "01012345678",
                "test@example.com",
                Country.VIETNAM,
                Set.of(TermsType.SERVICE, TermsType.PRIVACY),
                "token"
        );

        assertThatThrownBy(() -> userService.createUser(req, UUID.randomUUID().toString()))
                .isInstanceOf(BadRequestException.class);

        assertThat(activeConnections).hasValue(0);
    }
}
