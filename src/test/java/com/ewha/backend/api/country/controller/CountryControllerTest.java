package com.ewha.backend.api.country.controller;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend.entity.user.Role;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;

class CountryControllerTest extends ControllerTest {

    @Test
    @DisplayName("기본은 모든 국가가 상담 가능이고, 관리자가 상태를 바꾼다")
    void countries() throws Exception {
        Cookie token = login(saveUser("country_admin", Role.ADMIN));

        mockMvc
                .perform(get("/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(6))
                .andExpect(jsonPath("$.data[0].status").value("AVAILABLE"))
                .andDo(
                        document(
                                "country/get-countries",
                                ApiDocumentUtils
                                        .pageFields(
                                                fieldWithPath("country").description("국가"),
                                                fieldWithPath("name").description("국가 이름"),
                                                fieldWithPath("status").description("AVAILABLE, PAUSED")
                                        )
                        )
                );
        for (String status : new String[]{"AVAILABLE", "PAUSED"}) {
            mockMvc
                    .perform(
                            json(patch("/admin/countries/{country}", "UZBEKISTAN"), Map.of("status", status))
                                    .cookie(token)
                    )
                    .andExpect(status().isOk())
                    .andDo(
                            document(
                                    "country/admin-update-country",
                                    requestFields(fieldWithPath("status").description("AVAILABLE, PAUSED")),
                                    ApiDocumentUtils.commonResult()
                            )
                    );
        }
        mockMvc.perform(get("/countries")).andExpect(jsonPath("$.data[0].status").value("PAUSED"));
        mockMvc
                .perform(
                        json(patch("/admin/countries/{country}", "UNDECIDED"), Map.of("status", "PAUSED")).cookie(token)
                )
                .andExpect(status().isBadRequest());
    }
}
