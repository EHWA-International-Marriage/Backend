package com.ewha.backend.api.user.controller;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend._core.infrastructure.converter.PhoneHasher;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;

class AdminUserControllerTest extends ControllerTest {

    private static final String PHONE = "01055556666";

    @Autowired
    PhoneHasher phoneHasher;

    private User   admin;
    private Cookie token;
    private User   user;

    @BeforeEach
    void setUp() {
        admin = saveUser("user_admin", Role.ADMIN);
        token = login(admin);
        user = saveUser("target_user", Role.USER);
        user.updateProfile("김철수", PHONE, phoneHasher.hash(PHONE), "kim@example.com", Country.VIETNAM);
    }

    @Test
    @DisplayName("아이디·이름의 일부나 휴대폰 번호로 찾고, 목록에서는 연락처를 가린다")
    void searchUsers() throws Exception {
        for (String keyword : new String[]{"target", "철수", "010-5555-6666"}) {
            mockMvc
                    .perform(
                            get("/admin/users")
                                    .queryParam("keyword", keyword)
                                    .queryParam("status", "ACTIVE")
                                    .cookie(token)
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(1))
                    .andExpect(jsonPath("$.data[0].phone").value("010-****-6666"));
        }
        mockMvc
                .perform(get("/admin/users").cookie(token))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andDo(
                        document(
                                "user/admin-search-users",
                                ApiDocumentUtils
                                        .pageFields(
                                                fieldWithPath("id").description("회원 ID"),
                                                fieldWithPath("loginId").description("아이디"),
                                                fieldWithPath("name").description("이름"),
                                                fieldWithPath("phone").description("가린 휴대폰 번호"),
                                                fieldWithPath("country").description("관심 국가"),
                                                fieldWithPath("status").description("ACTIVE, SUSPENDED, WITHDRAWN"),
                                                fieldWithPath("createdAt").description("가입 시각")
                                        )
                        )
                );
    }

    @Test
    @DisplayName("상세 조회는 기록이 남고, 기록을 조건으로 찾을 수 있다")
    void getUserAndLogs() throws Exception {
        mockMvc
                .perform(get("/admin/users/{id}", user.getId()).cookie(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.phone").value(PHONE))
                .andDo(
                        document(
                                "user/admin-get-user",
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("id").description("회원 ID"),
                                                fieldWithPath("loginId").description("아이디"),
                                                fieldWithPath("name").description("이름"),
                                                fieldWithPath("phone").description("휴대폰 번호"),
                                                fieldWithPath("email").description("이메일"),
                                                fieldWithPath("country").description("관심 국가"),
                                                fieldWithPath("role").description("USER, ADMIN"),
                                                fieldWithPath("status").description("ACTIVE, SUSPENDED, WITHDRAWN"),
                                                fieldWithPath("createdAt").description("가입 시각")
                                        )
                        )
                );

        mockMvc
                .perform(
                        get("/admin/logs")
                                .queryParam("userId", admin.getId().toString())
                                .queryParam("action", "USER_READ")
                                .cookie(token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].loginId").value("user_admin"))
                .andExpect(jsonPath("$.data[0].targetId").value(user.getId()))
                .andDo(
                        document(
                                "admin/search-logs",
                                ApiDocumentUtils
                                        .pageFields(
                                                fieldWithPath("id").description("기록 ID"),
                                                fieldWithPath("loginId").description("관리자 아이디"),
                                                fieldWithPath("action").description("행동"),
                                                fieldWithPath("targetId").description("대상 ID"),
                                                fieldWithPath("ip").description("IP"),
                                                fieldWithPath("createdAt").description("시각")
                                        )
                        )
                );
        mockMvc
                .perform(get("/admin/logs").queryParam("action", "USER_SUSPEND").cookie(token))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    @DisplayName("정지하면 바로 로그아웃되고, 해제할 수 있다. 자기 자신은 정지할 수 없다")
    void updateStatus() throws Exception {
        Cookie userToken = login(user);

        mockMvc
                .perform(
                        json(patch("/admin/users/{id}/status", user.getId()), Map.of("status", "SUSPENDED"))
                                .cookie(token)
                )
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "user/admin-update-status",
                                requestFields(fieldWithPath("status").description("ACTIVE, SUSPENDED")),
                                ApiDocumentUtils.commonResult()
                        )
                );
        mockMvc.perform(get("/auth/me").cookie(userToken)).andExpect(status().isUnauthorized());

        mockMvc
                .perform(
                        json(patch("/admin/users/{id}/status", user.getId()), Map.of("status", "ACTIVE")).cookie(token)
                )
                .andExpect(status().isOk());
        mockMvc
                .perform(
                        json(patch("/admin/users/{id}/status", user.getId()), Map.of("status", "WITHDRAWN"))
                                .cookie(token)
                )
                .andExpect(status().isBadRequest());
        mockMvc
                .perform(
                        json(patch("/admin/users/{id}/status", admin.getId()), Map.of("status", "SUSPENDED"))
                                .cookie(token)
                )
                .andExpect(status().isBadRequest());
    }
}
