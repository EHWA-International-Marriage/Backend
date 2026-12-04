package com.ewha.backend.api.consult.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.web.servlet.ResultActions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.admin.AdminLog;
import com.ewha.backend.entity.admin.repository.AdminLogRepository;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.ConsultStatus;
import com.ewha.backend.entity.consult.repository.ConsultRepository;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;

class ConsultControllerTest extends ControllerTest {

    @Autowired
    ConsultRepository consultRepository;

    @Autowired
    AdminLogRepository adminLogRepository;

    @Test
    @DisplayName("비회원도 상담을 신청할 수 있다")
    void createConsult() throws Exception {
        apply(Map.of())
                .andExpect(status().isCreated())
                .andDo(
                        document(
                                "consult/create-consult",
                                requestFields(
                                        fieldWithPath("name").description("이름"),
                                        fieldWithPath("phone").description("휴대폰 번호"),
                                        fieldWithPath("country").description("희망 국가"),
                                        fieldWithPath("content").description("상담 내용 (2000자 이하)"),
                                        fieldWithPath("privacyAgreed").description("개인정보 수집 동의 (필수)"),
                                        fieldWithPath("turnstileToken").description("Turnstile 토큰")
                                ),
                                ApiDocumentUtils.dataFields(fieldWithPath("id").description("상담 ID"))
                        )
                );

        Consult consult = consultRepository.findAll().get(0);
        assertThat(consult.getUser()).isNull();
        assertThat(consult.getPhone()).isEqualTo("01012345678");
        assertThat(consult.getStatus()).isEqualTo(ConsultStatus.RECEIVED);
    }

    @ParameterizedTest
    @CsvSource({"name, ' '", "phone, 123", "country, MARS", "content, ' '", "privacyAgreed, false"})
    @DisplayName("입력값이 잘못되면 400")
    void invalidInput(String field, String value) throws Exception {
        apply(Map.of(field, value)).andExpect(status().isBadRequest());
        assertThat(consultRepository.count()).isZero();
    }

    @Test
    @DisplayName("한 시간에 5번 넘게 신청하면 429")
    void createConsultLimit() throws Exception {
        for (int i = 0; i < 5; i++) {
            apply(Map.of()).andExpect(status().isCreated());
        }
        apply(Map.of()).andExpect(status().isTooManyRequests());
    }

    @Test
    @DisplayName("공개 접수 현황에는 이름을 가리고 연락처와 내용을 넣지 않는다")
    void getConsultStatuses() throws Exception {
        save(null);

        mockMvc
                .perform(get("/consults"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("홍**"))
                .andExpect(jsonPath("$.data[0].phone").doesNotExist())
                .andExpect(jsonPath("$.data[0].content").doesNotExist())
                .andExpect(jsonPath("$.pageInfo.size").value(10))
                .andDo(
                        document(
                                "consult/get-consult-statuses",
                                ApiDocumentUtils
                                        .pageFields(
                                                fieldWithPath("name").description("가린 이름"),
                                                fieldWithPath("country").description("희망 국가"),
                                                fieldWithPath("status").description("RECEIVED, IN_PROGRESS, DONE"),
                                                fieldWithPath("createdAt").description("신청 시각")
                                        )
                        )
                );
    }

    @Test
    @DisplayName("내 상담만 볼 수 있다")
    void getMyConsults() throws Exception {
        User user = saveUser("consult_user", Role.USER);
        Consult mine = save(user);
        Consult others = save(saveUser("other_user", Role.USER));
        Cookie token = login(user);

        mockMvc
                .perform(get("/auth/consults").cookie(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(mine.getId()));
        mockMvc
                .perform(get("/auth/consults/{id}", mine.getId()).cookie(token))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "consult/get-my-consult",
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("id").description("상담 ID"),
                                                fieldWithPath("country").description("희망 국가"),
                                                fieldWithPath("content").description("상담 내용"),
                                                fieldWithPath("status").description("RECEIVED, IN_PROGRESS, DONE"),
                                                fieldWithPath("createdAt").description("신청 시각")
                                        )
                        )
                );
        mockMvc.perform(get("/auth/consults/{id}", others.getId()).cookie(token)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("관리자는 조건으로 검색하고 상세를 보며, 상세 조회는 기록이 남는다")
    void adminRead() throws Exception {
        Consult consult = save(null);
        User admin = saveUser("consult_admin", Role.ADMIN);
        Cookie token = login(admin);

        mockMvc
                .perform(
                        get("/admin/consults")
                                .queryParam("status", "RECEIVED")
                                .queryParam("country", "VIETNAM")
                                .cookie(token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].phone").value("010-****-5678"));
        mockMvc
                .perform(get("/admin/consults").queryParam("status", "DONE").cookie(token))
                .andExpect(jsonPath("$.data.length()").value(0));
        mockMvc
                .perform(get("/admin/consults/{id}", consult.getId()).cookie(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.phone").value("01012345678"))
                .andDo(
                        document(
                                "consult/admin-get-consult",
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("id").description("상담 ID"),
                                                fieldWithPath("name").description("이름"),
                                                fieldWithPath("phone").description("휴대폰 번호"),
                                                fieldWithPath("country").description("희망 국가"),
                                                fieldWithPath("content").description("상담 내용"),
                                                fieldWithPath("status").description("RECEIVED, IN_PROGRESS, DONE"),
                                                fieldWithPath("adminMemo")
                                                        .type(JsonFieldType.STRING)
                                                        .description("관리자 메모")
                                                        .optional(),
                                                fieldWithPath("createdAt").description("신청 시각")
                                        )
                        )
                );

        AdminLog log = adminLogRepository.findAll().get(0);
        assertThat(log.getAction()).isEqualTo(AdminAction.CONSULT_READ);
        assertThat(log.getTargetId()).isEqualTo(consult.getId());
        assertThat(log.getUser().getId()).isEqualTo(admin.getId());
    }

    @Test
    @DisplayName("관리자는 상태와 메모를 바꾸고 삭제할 수 있다. 일반 회원은 403")
    void adminWrite() throws Exception {
        Consult consult = save(null);
        Cookie token = login(saveUser("consult_admin", Role.ADMIN));

        mockMvc
                .perform(
                        json(
                                patch("/admin/consults/{id}", consult.getId()),
                                Map.of("status", "IN_PROGRESS", "adminMemo", "전화 완료")
                        ).cookie(token)
                )
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "consult/admin-update-consult",
                                requestFields(
                                        fieldWithPath("status").description("RECEIVED, IN_PROGRESS, DONE").optional(),
                                        fieldWithPath("adminMemo").description("관리자 메모").optional()
                                ),
                                ApiDocumentUtils.commonResult()
                        )
                );
        assertThat(consult.getStatus()).isEqualTo(ConsultStatus.IN_PROGRESS);
        assertThat(consult.getAdminMemo()).isEqualTo("전화 완료");

        mockMvc
                .perform(
                        delete("/admin/consults/{id}", consult.getId())
                                .cookie(login(saveUser("normal_user", Role.USER)))
                )
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/admin/consults/{id}", consult.getId()).cookie(token)).andExpect(status().isOk());
        assertThat(consultRepository.findById(consult.getId())).isEmpty();
    }

    private Consult save(User user) {
        return consultRepository
                .save(Consult.of(user, "홍길동", "01012345678", Country.VIETNAM, "상담 내용입니다.", Instant.now()));
    }

    private ResultActions apply(Map<String, ?> overrides) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "홍길동");
        body.put("phone", "010-1234-5678");
        body.put("country", "VIETNAM");
        body.put("content", "상담 내용입니다.");
        body.put("privacyAgreed", true);
        body.put("turnstileToken", "token");
        body.putAll(overrides);
        return mockMvc.perform(json(post("/consults"), body));
    }
}
