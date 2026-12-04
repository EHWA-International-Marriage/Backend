package com.ewha.backend.api.seo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend.api.seo.event.ContentChangedEvent;
import com.ewha.backend.api.seo.service.SeoService;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity._common.SeoMeta;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;
import com.ewha.backend.entity.board.repository.BoardRepository;
import com.ewha.backend.entity.seo.SlugHistory;
import com.ewha.backend.entity.seo.SlugTarget;
import com.ewha.backend.entity.seo.repository.SlugHistoryRepository;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;
import com.ewha.backend.entity.showcase.repository.ShowcaseRepository;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;

@RecordApplicationEvents
class SeoControllerTest extends ControllerTest {

    private static final Instant PAST   = Instant.now().minusSeconds(3600);
    private static final Instant FUTURE = Instant.now().plusSeconds(3600);

    @Autowired
    ApplicationEvents events;

    @Autowired
    SeoService seoService;

    @Autowired
    ShowcaseRepository showcaseRepository;

    @Autowired
    BoardRepository boardRepository;

    @Autowired
    SlugHistoryRepository slugHistoryRepository;

    @Autowired
    EntityManager entityManager;

    private User admin;

    @BeforeEach
    void setUp() {
        admin = saveUser("seo_admin", Role.ADMIN);
    }

    @Test
    @DisplayName("사이트맵에는 공개된 글만 넣고 한글 주소는 인코딩한다")
    void getSitemap() throws Exception {
        saveShowcase("사례", PAST);
        saveShowcase("reserved", FUTURE);
        saveBoard(BoardType.NOTICE, "notice-1");
        saveBoard(BoardType.STORY, null);

        mockMvc
                .perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "max-age=60, public"))
                .andExpect(header().exists(HttpHeaders.ETAG))
                .andExpect(content().string(containsString("<loc>https://example.com/cases/%EC%82%AC%EB%A1%80/</loc>")))
                .andExpect(content().string(containsString("<loc>https://example.com/notice/notice-1/</loc>")))
                .andExpect(content().string(not(containsString("reserved"))))
                .andExpect(content().string(not(containsString("community"))))
                .andDo(document("seo/get-sitemap"));
    }

    @Test
    @DisplayName("이전 주소를 새 주소로 연결한다")
    void getRedirects() throws Exception {
        long showcaseId = saveShowcase("new", PAST).getId();
        long boardId = saveBoard(BoardType.NOTICE, "new-notice").getId();
        slugHistoryRepository.save(SlugHistory.of(SlugTarget.SHOWCASE, showcaseId, "old"));
        slugHistoryRepository.save(SlugHistory.of(SlugTarget.BOARD, boardId, "old-notice"));

        mockMvc
                .perform(get("/redirects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].from").value("/cases/old/"))
                .andExpect(jsonPath("$.data[0].to").value("/cases/new/"))
                .andExpect(jsonPath("$.data[1].from").value("/notice/old-notice/"))
                .andDo(
                        document(
                                "seo/get-redirects",
                                ApiDocumentUtils
                                        .pageFields(
                                                fieldWithPath("from").description("이전 경로"),
                                                fieldWithPath("to").description("새 경로")
                                        )
                        )
                );
    }

    @Test
    @DisplayName("공개된 글이 바뀔 때만 알린다. 공개 글을 임시저장으로 되돌려도 알린다")
    void contentChangedEvent() throws Exception {
        Cookie token = login(admin);
        Map<String, Object> body = new HashMap<>();
        body.put("type", "NOTICE");
        body.put("title", "공지");
        body.put("content", "본문");
        body.put("fileIds", List.of());
        body.put("slug", "notice-1");
        mockMvc.perform(json(post("/admin/boards"), body).cookie(token)).andExpect(status().isCreated());
        assertThat(events.stream(ContentChangedEvent.class)).isEmpty();

        long id = boardRepository.findBySlug("notice-1").orElseThrow().getId();
        body.put("publishedAt", PAST.toString());
        mockMvc.perform(json(put("/admin/boards/{id}", id), body).cookie(token)).andExpect(status().isOk());
        body.remove("publishedAt");
        mockMvc.perform(json(put("/admin/boards/{id}", id), body).cookie(token)).andExpect(status().isOk());

        ContentChangedEvent expected = ContentChangedEvent.of("/notice/notice-1/");
        assertThat(events.stream(ContentChangedEvent.class)).containsExactly(expected, expected);
    }

    @Test
    @DisplayName("예약 시각이 막 지난 글을 알린다")
    void notifyReservedContents() {
        Showcase reserved = saveShowcase("reserved", Instant.now().minusSeconds(60));
        saveShowcase("written-now", Instant.now().minusSeconds(60));
        entityManager.flush();
        entityManager
                .createQuery("update Showcase s set s.updatedAt = :updatedAt where s.id = :id")
                .setParameter("updatedAt", PAST)
                .setParameter("id", reserved.getId())
                .executeUpdate();

        seoService.notifyReservedContents();

        assertThat(events.stream(ContentChangedEvent.class))
                .containsExactly(ContentChangedEvent.of("/cases/reserved/"));
    }

    private Showcase saveShowcase(String slug, Instant publishedAt) {
        return showcaseRepository
                .save(
                        Showcase
                                .of(
                                        ShowcaseType.CASE,
                                        Country.VIETNAM,
                                        null,
                                        "제목",
                                        "요약",
                                        "본문",
                                        null,
                                        publishedAt,
                                        slug,
                                        SeoMeta.EMPTY
                                )
                );
    }

    private Board saveBoard(BoardType type, String slug) {
        return boardRepository.save(Board.of(admin, type, "제목", "본문", PAST, slug, SeoMeta.EMPTY));
    }
}
