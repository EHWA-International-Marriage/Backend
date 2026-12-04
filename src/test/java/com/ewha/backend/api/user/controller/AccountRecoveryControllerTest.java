package com.ewha.backend.api.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.ewha.backend._core.infrastructure.client.MailClient;
import com.ewha.backend._core.infrastructure.converter.PhoneHasher;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;

class AccountRecoveryControllerTest extends ControllerTest {

    private static final String PHONE = "01077778888";
    private static final String EMAIL = "hong@example.com";

    @MockitoBean
    MailClient mailClient;

    @Autowired
    PhoneHasher phoneHasher;

    @Autowired
    PasswordEncoder passwordEncoder;

    private User user;

    @BeforeEach
    void setUp() {
        user = saveUser("lost_user", Role.USER);
        user.updateProfile("홍길동", PHONE, phoneHasher.hash(PHONE), EMAIL, Country.VIETNAM);
    }

    @Test
    @DisplayName("이름과 휴대폰 번호가 맞으면 가입한 이메일로 아이디를 보낸다")
    void sendLoginId() throws Exception {
        mockMvc
                .perform(json(post("/login-id-reminders"), Map.of("name", "홍길동", "phone", "010-7777-8888")))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "user/send-login-id",
                                requestFields(
                                        fieldWithPath("name").description("이름"),
                                        fieldWithPath("phone").description("휴대폰 번호")
                                ),
                                ApiDocumentUtils.commonResult()
                        )
                );
        verify(mailClient).send(eq(EMAIL), anyString(), contains("lost_user"));
    }

    @Test
    @DisplayName("일치하는 회원이 없어도 똑같이 200이고 메일은 보내지 않는다. 여러 번 요청하면 429")
    void notMatched() throws Exception {
        Map<String, String> reminder = Map.of("name", "다른이름", "phone", PHONE);
        mockMvc.perform(json(post("/login-id-reminders"), reminder)).andExpect(status().isOk());
        mockMvc
                .perform(json(post("/password-resets"), Map.of("loginId", "lost_user", "email", "other@example.com")))
                .andExpect(status().isOk());
        mockMvc
                .perform(json(post("/password-resets"), Map.of("loginId", "no_such_user", "email", EMAIL)))
                .andExpect(status().isOk());
        verifyNoInteractions(mailClient);

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(json(post("/login-id-reminders"), reminder)).andExpect(status().isOk());
        }
        mockMvc.perform(json(post("/login-id-reminders"), reminder)).andExpect(status().isTooManyRequests());
    }

    @Test
    @DisplayName("메일의 토큰으로 비밀번호를 한 번만 바꿀 수 있고, 기존 로그인은 모두 풀린다")
    void resetPassword() throws Exception {
        Cookie oldToken = login(user);
        mockMvc
                .perform(json(post("/password-resets"), Map.of("loginId", "lost_user", "email", EMAIL)))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "user/send-password-reset",
                                requestFields(
                                        fieldWithPath("loginId").description("아이디"),
                                        fieldWithPath("email").description("가입한 이메일")
                                ),
                                ApiDocumentUtils.commonResult()
                        )
                );
        ArgumentCaptor<String> text = ArgumentCaptor.forClass(String.class);
        verify(mailClient).send(eq(EMAIL), anyString(), text.capture());
        String token = text.getValue().split("#token=")[1].split("\\s")[0];
        Map<String, String> body = Map.of("token", token, "password", "newPass1!", "passwordConfirm", "newPass1!");

        mockMvc
                .perform(json(patch("/password-resets"), body))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "user/reset-password",
                                requestFields(
                                        fieldWithPath("token").description("메일 주소의 #token 값"),
                                        fieldWithPath("password").description("새 비밀번호"),
                                        fieldWithPath("passwordConfirm").description("새 비밀번호 확인")
                                ),
                                ApiDocumentUtils.commonResult()
                        )
                );

        assertThat(passwordEncoder.matches("newPass1!", user.getPassword())).isTrue();
        mockMvc.perform(get("/auth/me").cookie(oldToken)).andExpect(status().isUnauthorized());
        mockMvc.perform(json(patch("/password-resets"), body)).andExpect(status().isBadRequest());
    }
}
