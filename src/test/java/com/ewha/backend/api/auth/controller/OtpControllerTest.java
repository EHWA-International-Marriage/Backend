package com.ewha.backend.api.auth.controller;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.ResultActions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.api.auth.service.OtpService;
import com.ewha.backend.api.auth.service.TotpProvider;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;
import com.ewha.backend.support.UserFixture;

class OtpControllerTest extends ControllerTest {

    private static final String LOGIN_ID = "otp_admin";
    private static final String PASSWORD = "password1!";

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    TotpProvider totpProvider;

    @BeforeEach
    void setUp() {
        userRepository.save(UserFixture.createAdminWithoutOtp(LOGIN_ID, passwordEncoder.encode(PASSWORD)));
    }

    @Test
    @DisplayName("관리자는 2단계 인증을 설정하고 코드로 로그인해야 관리자 기능을 쓸 수 있다")
    void setUpAndLogin() throws Exception {
        Cookie limited = accessToken(signIn(null).andExpect(status().isOk()));
        mockMvc.perform(get("/admin/users").cookie(limited)).andExpect(status().isForbidden());

        String body = mockMvc
                .perform(post("/auth/otp").cookie(limited))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.uri").value(startsWith("otpauth://totp/EWHA:otp_admin?secret=")))
                .andDo(
                        document(
                                "session/create-otp",
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("secret").description("인증 앱에 직접 입력할 키"),
                                                fieldWithPath("uri").description("QR 코드로 보여줄 주소")
                                        )
                        )
                )
                .andReturn()
                .getResponse()
                .getContentAsString();
        String secret = jsonMapper.readTree(body).at("/data/secret").asString();

        mockMvc
                .perform(json(put("/auth/otp"), Map.of("code", "wrong")).cookie(limited))
                .andExpect(status().isBadRequest());
        mockMvc
                .perform(json(put("/auth/otp"), Map.of("code", code(secret, 0))).cookie(limited))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "session/confirm-otp",
                                requestFields(fieldWithPath("code").description("인증 앱의 6자리 코드")),
                                ApiDocumentUtils.commonResult()
                        )
                );
        mockMvc.perform(get("/auth/me").cookie(limited)).andExpect(status().isUnauthorized());

        expectUnauthorized(signIn(null), OtpService.REQUIRED_MESSAGE);
        expectUnauthorized(signIn("wrong"), OtpService.INVALID_MESSAGE);
        Cookie admin = accessToken(signIn(code(secret, 1)).andExpect(status().isOk()));
        mockMvc.perform(get("/admin/users").cookie(admin)).andExpect(status().isOk());
        expectUnauthorized(signIn(code(secret, 1)), OtpService.INVALID_MESSAGE); // 이미 쓴 코드
        mockMvc.perform(post("/auth/otp").cookie(admin)).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("코드를 5번 틀리면 맞는 비밀번호로도 429")
    void limit() throws Exception {
        userRepository.findByLoginId(LOGIN_ID).orElseThrow().enableOtp(totpProvider.createSecret());

        for (int i = 0; i < 5; i++) {
            expectUnauthorized(signIn("wrong"), OtpService.INVALID_MESSAGE);
        }
        signIn("wrong").andExpect(status().isTooManyRequests());
    }

    @Test
    @DisplayName("일반 회원은 설정할 수 없다")
    void memberForbidden() throws Exception {
        mockMvc
                .perform(post("/auth/otp").cookie(login(saveUser("normal_user", Role.USER))))
                .andExpect(status().isForbidden());
    }

    private ResultActions signIn(String otpCode) throws Exception {
        Map<String, Object> body = new HashMap<>(Map.of("loginId", LOGIN_ID, "password", PASSWORD));
        body.put("otpCode", otpCode);
        return mockMvc.perform(json(post("/sessions"), body));
    }

    private String code(String secret, int offset) {
        long step = Instant.now().getEpochSecond() / 30 + offset;
        return ReflectionTestUtils.invokeMethod(totpProvider, "createCode", secret, step);
    }

    private static void expectUnauthorized(ResultActions result, String message) throws Exception {
        result.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value(message));
    }

    private static Cookie accessToken(ResultActions result) {
        return result.andReturn().getResponse().getCookie(AuthCookieManager.ACCESS_TOKEN);
    }
}
