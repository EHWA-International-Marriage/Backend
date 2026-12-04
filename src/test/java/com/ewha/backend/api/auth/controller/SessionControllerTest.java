package com.ewha.backend.api.auth.controller;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;
import com.ewha.backend.entity.user.exception.LoginFailedException;
import com.ewha.backend.entity.user.repository.UserRepository;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.UserFixture;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestDocs
@ActiveProfiles("test")
@Transactional
class SessionControllerTest {

    private static final String LOGIN_ID = "login_user";
    private static final String PASSWORD = "password1!";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    // 로그인 실패 횟수가 테스트끼리 섞이지 않게 한다
    private final String ip = UUID.randomUUID().toString();

    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(UserFixture.create(LOGIN_ID, passwordEncoder.encode(PASSWORD)));
    }

    @Test
    @DisplayName("로그인하면 토큰 쿠키를 내려주고, refresh 쿠키는 /sessions로만 전송된다")
    void login() throws Exception {
        ResultActions result = login(LOGIN_ID, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly(AuthCookieManager.ACCESS_TOKEN, true))
                .andExpect(cookie().path(AuthCookieManager.ACCESS_TOKEN, "/"))
                .andExpect(cookie().httpOnly(AuthCookieManager.REFRESH_TOKEN, true))
                .andExpect(cookie().path(AuthCookieManager.REFRESH_TOKEN, "/sessions"))
                .andDo(
                        document(
                                "session/login",
                                requestFields(
                                        fieldWithPath("loginId").description("아이디"),
                                        fieldWithPath("password").description("비밀번호"),
                                        fieldWithPath("otpCode")
                                                .type(JsonFieldType.STRING)
                                                .description("인증 앱의 6자리 코드 (관리자만)")
                                                .optional()
                                ),
                                ApiDocumentUtils.commonResult()
                        )
                );

        mockMvc
                .perform(get("/auth/me").cookie(tokenOf(result, AuthCookieManager.ACCESS_TOKEN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.loginId").value(LOGIN_ID));
    }

    @Test
    @DisplayName("없는 아이디, 틀린 비밀번호, 탈퇴한 회원은 같은 메시지로 401")
    void loginFailed() throws Exception {
        expectLoginFailed(login("no_such_user", PASSWORD));
        expectLoginFailed(login(LOGIN_ID, "wrong"));

        UserFixture.changeStatus(user, UserStatus.WITHDRAWN);
        expectLoginFailed(login(LOGIN_ID, PASSWORD));
    }

    @Test
    @DisplayName("5번 연속 실패하면 맞는 비밀번호도 429, 성공하면 횟수를 초기화한다")
    void loginLimit() throws Exception {
        for (int i = 0; i < 4; i++) {
            expectLoginFailed(login(LOGIN_ID, "wrong"));
        }
        login(LOGIN_ID, PASSWORD).andExpect(status().isOk());

        for (int i = 0; i < 5; i++) {
            expectLoginFailed(login(LOGIN_ID.toUpperCase(), "wrong"));
        }
        login(LOGIN_ID, PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    @DisplayName("정지된 회원은 403")
    void suspended() throws Exception {
        UserFixture.changeStatus(user, UserStatus.SUSPENDED);
        login(LOGIN_ID, PASSWORD).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("재발급하면 새 토큰을 내려주고, 이미 쓴 refresh 토큰은 401")
    void refresh() throws Exception {
        Cookie refreshToken = tokenOf(login(LOGIN_ID, PASSWORD), AuthCookieManager.REFRESH_TOKEN);

        mockMvc
                .perform(post("/sessions/refresh").cookie(refreshToken))
                .andExpect(status().isOk())
                .andExpect(cookie().exists(AuthCookieManager.ACCESS_TOKEN))
                .andDo(document("session/refresh", ApiDocumentUtils.commonResult()));
        mockMvc.perform(post("/sessions/refresh").cookie(refreshToken)).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/sessions/refresh")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("로그인한 뒤 정지된 회원은 재발급할 수 없다")
    void refreshSuspended() throws Exception {
        Cookie refreshToken = tokenOf(login(LOGIN_ID, PASSWORD), AuthCookieManager.REFRESH_TOKEN);
        UserFixture.changeStatus(user, UserStatus.SUSPENDED);

        mockMvc.perform(post("/sessions/refresh").cookie(refreshToken)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("로그아웃하면 쿠키를 지우고 두 토큰 모두 쓸 수 없다")
    void logout() throws Exception {
        ResultActions result = login(LOGIN_ID, PASSWORD);
        Cookie accessToken = tokenOf(result, AuthCookieManager.ACCESS_TOKEN);
        Cookie refreshToken = tokenOf(result, AuthCookieManager.REFRESH_TOKEN);

        mockMvc
                .perform(delete("/sessions").cookie(accessToken, refreshToken))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge(AuthCookieManager.ACCESS_TOKEN, 0))
                .andExpect(cookie().maxAge(AuthCookieManager.REFRESH_TOKEN, 0))
                .andDo(document("session/logout", ApiDocumentUtils.commonResult()));

        mockMvc.perform(get("/auth/me").cookie(accessToken)).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/sessions/refresh").cookie(refreshToken)).andExpect(status().isUnauthorized());
    }

    private ResultActions login(String loginId, String password) throws Exception {
        return mockMvc
                .perform(
                        post("/sessions")
                                .with(request -> {
                                    request.setRemoteAddr(ip);
                                    return request;
                                })
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        jsonMapper.writeValueAsString(Map.of("loginId", loginId, "password", password))
                                )
                );
    }

    private static void expectLoginFailed(ResultActions result) throws Exception {
        result
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(LoginFailedException.MESSAGE))
                .andExpect(cookie().doesNotExist(AuthCookieManager.ACCESS_TOKEN));
    }

    private static Cookie tokenOf(ResultActions result, String name) {
        return result.andReturn().getResponse().getCookie(name);
    }
}
