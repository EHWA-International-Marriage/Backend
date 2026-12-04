package com.ewha.backend.api.showcase.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.web.servlet.ResultActions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.ewha.backend.entity.file.StoredFile;
import com.ewha.backend.entity.file.repository.StoredFileRepository;
import com.ewha.backend.entity.seo.SlugHistory;
import com.ewha.backend.entity.seo.repository.SlugHistoryRepository;
import com.ewha.backend.entity.showcase.repository.ShowcaseRepository;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;

class ShowcaseControllerTest extends ControllerTest {

    private static final String SLUG = "베트남-f6-비자-발급";

    @Autowired
    ShowcaseRepository showcaseRepository;

    @Autowired
    StoredFileRepository storedFileRepository;

    @Autowired
    SlugHistoryRepository slugHistoryRepository;

    private User   admin;
    private Cookie token;

    @BeforeEach
    void setUp() {
        admin = saveUser("showcase_admin", Role.ADMIN);
        token = login(admin);
    }

    @Test
    @DisplayName("등록하면 목록과 상세에서 볼 수 있고, 비어 있는 SEO 항목은 자동으로 채운다")
    void createAndRead() throws Exception {
        StoredFile second = saveImage("b");
        StoredFile first = saveImage("a");

        create(Map.of("fileIds", List.of(first.getId(), second.getId())))
                .andExpect(status().isCreated())
                .andDo(
                        document(
                                "showcase/admin-create-showcase",
                                requestFields(
                                        fieldWithPath("type").description("CASE(결혼스토리), COUPLE(성혼커플)"),
                                        fieldWithPath("country").description("국가"),
                                        optional("visaType", "비자 종류"),
                                        fieldWithPath("title").description("제목"),
                                        fieldWithPath("summary").description("요약"),
                                        fieldWithPath("content").description("본문 HTML"),
                                        optional("result", "결과"),
                                        optional("publishedAt", "발행 시각. 없으면 임시저장, 미래면 예약 발행"),
                                        fieldWithPath("fileIds").description("사진 ID 목록. 첫 번째가 대표 이미지"),
                                        fieldWithPath("slug").description("주소 (영문 소문자, 숫자, 한글, -)"),
                                        optional("metaTitle", "검색 제목"),
                                        optional("metaDescription", "검색 설명"),
                                        optional("ogImage", "공유 이미지 주소")
                                ),
                                ApiDocumentUtils.dataFields(fieldWithPath("id").description("글 ID"))
                        )
                );

        mockMvc
                .perform(get("/showcases").queryParam("type", "CASE").queryParam("country", "VIETNAM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].thumbnailUrl").value("https://cdn.example.com/a"))
                .andDo(
                        document(
                                "showcase/search-showcases",
                                ApiDocumentUtils
                                        .pageFields(
                                                fieldWithPath("type").description("종류"),
                                                fieldWithPath("country").description("국가"),
                                                optional("visaType", "비자 종류"),
                                                fieldWithPath("title").description("제목"),
                                                fieldWithPath("summary").description("요약"),
                                                optional("result", "결과"),
                                                fieldWithPath("slug").description("주소"),
                                                optional("thumbnailUrl", "대표 이미지"),
                                                fieldWithPath("publishedAt").description("발행 시각")
                                        )
                        )
                );
        mockMvc
                .perform(get("/showcases/{slug}", SLUG))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").value("<p>본문</p>"))
                .andExpect(jsonPath("$.data.images[1]").value("https://cdn.example.com/b"))
                .andExpect(jsonPath("$.data.metaTitle").value("제목"))
                .andExpect(jsonPath("$.data.metaDescription").value("요약"))
                .andExpect(jsonPath("$.data.ogImage").value("https://cdn.example.com/a"))
                .andDo(
                        document(
                                "showcase/get-showcase",
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("type").description("종류"),
                                                fieldWithPath("country").description("국가"),
                                                optional("visaType", "비자 종류"),
                                                fieldWithPath("title").description("제목"),
                                                fieldWithPath("summary").description("요약"),
                                                fieldWithPath("content").description("본문 HTML"),
                                                optional("result", "결과"),
                                                fieldWithPath("images").description("사진 주소 목록"),
                                                fieldWithPath("slug").description("주소"),
                                                fieldWithPath("metaTitle").description("검색 제목"),
                                                fieldWithPath("metaDescription").description("검색 설명"),
                                                optional("ogImage", "공유 이미지 주소"),
                                                fieldWithPath("publishedAt").description("발행 시각"),
                                                fieldWithPath("updatedAt").description("수정 시각")
                                        )
                        )
                );
    }

    @Test
    @DisplayName("임시저장과 예약 글은 공개되지 않고 관리자 목록에만 보인다")
    void unpublished() throws Exception {
        Map<String, Object> draft = new HashMap<>(Map.of("slug", "draft"));
        draft.put("publishedAt", null);
        create(draft).andExpect(status().isCreated());
        create(Map.of("slug", "reserved", "publishedAt", Instant.now().plusSeconds(3600).toString()))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/showcases")).andExpect(jsonPath("$.data.length()").value(0));
        mockMvc.perform(get("/showcases/{slug}", "draft")).andExpect(status().isNotFound());
        mockMvc.perform(get("/showcases/{slug}", "reserved")).andExpect(status().isNotFound());
        mockMvc
                .perform(get("/admin/showcases").cookie(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Upper", "a--b", "-a", "a b", "a/b", "admin", ""})
    @DisplayName("주소 형식이 잘못되면 400")
    void invalidSlug(String slug) throws Exception {
        create(Map.of("slug", slug)).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("주소를 바꾸면 이전 주소를 남기고, 되돌리면 이전 주소 목록에서 뺀다")
    void updateSlug() throws Exception {
        create(Map.of()).andExpect(status().isCreated());
        long id = showcaseRepository.findBySlug(SLUG).orElseThrow().getId();

        mockMvc
                .perform(json(put("/admin/showcases/{id}", id), body(Map.of("slug", "new-slug"))).cookie(token))
                .andExpect(status().isOk());
        assertThat(slugHistoryRepository.findAll()).extracting(SlugHistory::getSlug).containsExactly(SLUG);

        mockMvc
                .perform(json(put("/admin/showcases/{id}", id), body(Map.of())).cookie(token))
                .andExpect(status().isOk());
        assertThat(slugHistoryRepository.findAll()).extracting(SlugHistory::getSlug).containsExactly("new-slug");

        create(Map.of()).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("수정에서 빠진 사진은 삭제하고, 다른 글의 사진은 쓸 수 없다")
    void updateFiles() throws Exception {
        StoredFile file = saveImage("a");
        create(Map.of("fileIds", List.of(file.getId()))).andExpect(status().isCreated());
        long id = showcaseRepository.findBySlug(SLUG).orElseThrow().getId();

        create(Map.of("slug", "other", "fileIds", List.of(file.getId()))).andExpect(status().isNotFound());

        mockMvc
                .perform(json(put("/admin/showcases/{id}", id), body(Map.of())).cookie(token))
                .andExpect(status().isOk());
        assertThat(storedFileRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("관리자는 상세를 보고 삭제할 수 있다")
    void adminGetAndDelete() throws Exception {
        create(Map.of("fileIds", List.of(saveImage("a").getId()))).andExpect(status().isCreated());
        long id = showcaseRepository.findBySlug(SLUG).orElseThrow().getId();

        mockMvc
                .perform(get("/admin/showcases/{id}", id).cookie(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.files.length()").value(1))
                .andExpect(jsonPath("$.data.metaTitle").isEmpty());
        mockMvc.perform(delete("/admin/showcases/{id}", id).cookie(token)).andExpect(status().isOk());

        assertThat(showcaseRepository.findAll()).isEmpty();
        assertThat(storedFileRepository.findAll()).isEmpty();
    }

    private StoredFile saveImage(String key) {
        return storedFileRepository.save(StoredFile.of(admin, key, key + ".png", "image/webp", 1));
    }

    private ResultActions create(Map<String, ?> overrides) throws Exception {
        return mockMvc.perform(json(post("/admin/showcases"), body(overrides)).cookie(token));
    }

    private static Map<String, Object> body(Map<String, ?> overrides) {
        Map<String, Object> body = new HashMap<>();
        body.put("type", "CASE");
        body.put("country", "VIETNAM");
        body.put("title", "제목");
        body.put("summary", "요약");
        body.put("content", "<p>본문</p><script>x()</script>");
        body.put("publishedAt", Instant.now().minusSeconds(60).toString());
        body.put("fileIds", List.of());
        body.put("slug", SLUG);
        body.putAll(overrides);
        return body;
    }

    private static FieldDescriptor optional(String path, String description) {
        return fieldWithPath(path).type(JsonFieldType.STRING).description(description).optional();
    }
}
