package com.ewha.backend.api.board.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.subsectionWithPath;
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.admin.AdminLog;
import com.ewha.backend.entity.admin.repository.AdminLogRepository;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;
import com.ewha.backend.entity.board.Comment;
import com.ewha.backend.entity.board.repository.BoardRepository;
import com.ewha.backend.entity.board.repository.CommentRepository;
import com.ewha.backend.entity.file.StoredFile;
import com.ewha.backend.entity.file.repository.StoredFileRepository;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;

class BoardControllerTest extends ControllerTest {

    @Autowired
    BoardRepository boardRepository;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    StoredFileRepository storedFileRepository;

    @Autowired
    AdminLogRepository adminLogRepository;

    private User   writer;
    private Cookie writerToken;
    private Cookie otherToken;
    private User   admin;
    private Cookie adminToken;

    @BeforeEach
    void setUp() {
        writer = saveUser("board_writer", Role.USER);
        writerToken = login(writer);
        otherToken = login(saveUser("board_other", Role.USER));
        admin = saveUser("board_admin", Role.ADMIN);
        adminToken = login(admin);
    }

    @Test
    @DisplayName("회원이 쓴 글은 정화해서 저장하고, 공개 게시판이면 누구나 읽는다")
    void createAndReadOpenBoard() throws Exception {
        mockMvc
                .perform(
                        json(
                                post("/auth/boards"),
                                Map
                                        .of(
                                                "type",
                                                "STORY",
                                                "title",
                                                "결혼 준비",
                                                "content",
                                                "<b>본문</b><img src=\"https://evil.example/a.png\">"
                                        )
                        ).cookie(writerToken)
                )
                .andExpect(status().isCreated())
                .andDo(
                        document(
                                "board/create-board",
                                requestFields(
                                        fieldWithPath("type").description("STORY, LIFE, CONSULT"),
                                        fieldWithPath("title").description("제목"),
                                        fieldWithPath("content").description("본문 HTML")
                                ),
                                ApiDocumentUtils.dataFields(fieldWithPath("id").description("글 ID"))
                        )
                );
        Board board = boardRepository.findAll().get(0);
        commentRepository.save(Comment.of(board, admin, "축하드립니다."));

        mockMvc
                .perform(get("/boards").queryParam("type", "STORY").queryParam("keyword", "준비"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].writer").value("홍**"))
                .andExpect(jsonPath("$.data[0].commentCount").value(1))
                .andDo(
                        document(
                                "board/search-open-boards",
                                ApiDocumentUtils
                                        .pageFields(
                                                fieldWithPath("id").description("글 ID"),
                                                fieldWithPath("type").description("게시판"),
                                                fieldWithPath("title").description("제목"),
                                                fieldWithPath("writer").description("가린 작성자 이름"),
                                                optional("slug", "주소"),
                                                fieldWithPath("commentCount").description("댓글 수"),
                                                fieldWithPath("publishedAt").description("발행 시각")
                                        )
                        )
                );
        mockMvc
                .perform(get("/boards").queryParam("keyword", "없는 제목"))
                .andExpect(jsonPath("$.data.length()").value(0));
        mockMvc
                .perform(get("/boards/{id}", board.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").value("<b>본문</b>"))
                .andExpect(jsonPath("$.data.metaDescription").value("본문"))
                .andExpect(jsonPath("$.data.mine").value(false))
                .andExpect(jsonPath("$.data.comments[0].writer").value("이화국제결혼"))
                .andDo(
                        document(
                                "board/get-open-board",
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("id").description("글 ID"),
                                                fieldWithPath("type").description("게시판"),
                                                fieldWithPath("title").description("제목"),
                                                fieldWithPath("content").description("본문 HTML"),
                                                fieldWithPath("writer").description("가린 작성자 이름"),
                                                fieldWithPath("mine").description("내가 쓴 글인지"),
                                                subsectionWithPath("files").description("첨부파일 (id, name, url, size)"),
                                                subsectionWithPath("comments")
                                                        .description("댓글 (id, writer, content, mine, createdAt)"),
                                                optional("slug", "주소"),
                                                fieldWithPath("metaTitle").description("검색 제목"),
                                                fieldWithPath("metaDescription").description("검색 설명"),
                                                optional("ogImage", "공유 이미지 주소"),
                                                fieldWithPath("publishedAt").description("발행 시각"),
                                                fieldWithPath("updatedAt").description("수정 시각")
                                        )
                        )
                );
        mockMvc
                .perform(get("/boards/{id}", board.getId()).cookie(writerToken))
                .andExpect(jsonPath("$.data.mine").value(true));
    }

    @Test
    @DisplayName("상담 글은 작성자만 읽고, 관리자는 관리자 API로 읽으며 기록이 남는다")
    void consultBoard() throws Exception {
        Board board = save(writer, BoardType.CONSULT);

        mockMvc.perform(get("/boards/{id}", board.getId()).cookie(writerToken)).andExpect(status().isNotFound());
        mockMvc.perform(get("/boards").queryParam("type", "CONSULT")).andExpect(status().isNotFound());
        mockMvc.perform(get("/boards")).andExpect(jsonPath("$.data.length()").value(0));
        mockMvc.perform(get("/auth/boards/{id}", board.getId()).cookie(otherToken)).andExpect(status().isNotFound());
        mockMvc.perform(get("/auth/boards/{id}", board.getId()).cookie(writerToken)).andExpect(status().isOk());
        mockMvc
                .perform(get("/auth/boards").queryParam("type", "CONSULT").cookie(writerToken))
                .andExpect(jsonPath("$.data.length()").value(1));
        mockMvc
                .perform(get("/auth/boards").queryParam("type", "CONSULT").cookie(otherToken))
                .andExpect(jsonPath("$.data.length()").value(0));

        mockMvc
                .perform(get("/admin/boards/{id}", board.getId()).cookie(adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(writer.getId()));
        assertThat(adminLogRepository.findAll())
                .extracting(AdminLog::getAction)
                .containsExactly(AdminAction.BOARD_READ);
    }

    @Test
    @DisplayName("자료실은 회원만 읽는다")
    void archiveBoard() throws Exception {
        Board board = save(admin, BoardType.ARCHIVE);

        mockMvc.perform(get("/boards/{id}", board.getId())).andExpect(status().isNotFound());
        mockMvc.perform(get("/auth/boards/{id}", board.getId())).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/auth/boards/{id}", board.getId()).cookie(otherToken)).andExpect(status().isOk());
        mockMvc
                .perform(get("/auth/boards").queryParam("type", "ARCHIVE").cookie(otherToken))
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    @ParameterizedTest
    @EnumSource(value = BoardType.class, names = {"NOTICE", "ARCHIVE"})
    @DisplayName("관리자 게시판에는 회원이 글과 댓글을 쓸 수 없다")
    void adminOnlyBoard(BoardType type) throws Exception {
        mockMvc
                .perform(
                        json(post("/auth/boards"), Map.of("type", type.name(), "title", "제목", "content", "본문"))
                                .cookie(writerToken)
                )
                .andExpect(status().isForbidden());
        mockMvc
                .perform(
                        json(
                                post("/auth/boards/{boardId}/comments", save(admin, type).getId()),
                                Map.of("content", "댓글")
                        ).cookie(writerToken)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("내 글만 수정하고 삭제할 수 있다")
    void updateAndDelete() throws Exception {
        Board board = save(writer, BoardType.LIFE);
        commentRepository.save(Comment.of(board, admin, "댓글"));
        Map<String, String> body = Map.of("title", "새 제목", "content", "새 본문");

        mockMvc
                .perform(json(put("/auth/boards/{id}", board.getId()), body).cookie(otherToken))
                .andExpect(status().isForbidden());
        mockMvc
                .perform(json(put("/auth/boards/{id}", board.getId()), body).cookie(writerToken))
                .andExpect(status().isOk());
        assertThat(board.getTitle()).isEqualTo("새 제목");

        mockMvc
                .perform(delete("/auth/boards/{id}", board.getId()).cookie(otherToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/auth/boards/{id}", board.getId()).cookie(writerToken)).andExpect(status().isOk());
        assertThat(boardRepository.findAll()).isEmpty();
        assertThat(commentRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("상담 글에는 작성자와 관리자만 댓글을 쓰고, 관리자는 모든 댓글을 지울 수 있다")
    void comments() throws Exception {
        long boardId = save(writer, BoardType.CONSULT).getId();
        Map<String, String> body = Map.of("content", "답변입니다.");

        mockMvc
                .perform(json(post("/auth/boards/{boardId}/comments", boardId), body).cookie(otherToken))
                .andExpect(status().isNotFound());
        mockMvc
                .perform(json(post("/auth/boards/{boardId}/comments", boardId), body).cookie(adminToken))
                .andExpect(status().isCreated())
                .andDo(
                        document(
                                "board/create-comment",
                                requestFields(fieldWithPath("content").description("내용 (2000자 이하)")),
                                ApiDocumentUtils.dataFields(fieldWithPath("id").description("댓글 ID"))
                        )
                );
        mockMvc
                .perform(json(post("/auth/boards/{boardId}/comments", boardId), body).cookie(writerToken))
                .andExpect(status().isCreated());

        List<Comment> comments = commentRepository.findAllByBoardIdOrderById(boardId);
        long adminComment = comments.get(0).getId();
        long writerComment = comments.get(1).getId();
        mockMvc
                .perform(json(put("/auth/comments/{id}", adminComment), body).cookie(writerToken))
                .andExpect(status().isForbidden());
        mockMvc
                .perform(json(put("/auth/comments/{id}", writerComment), Map.of("content", "수정")).cookie(writerToken))
                .andExpect(status().isOk());
        mockMvc
                .perform(delete("/auth/comments/{id}", adminComment).cookie(writerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/auth/comments/{id}", writerComment).cookie(adminToken)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("관리자는 파일과 주소를 붙여 글을 등록·수정·삭제한다")
    void adminBoard() throws Exception {
        StoredFile file = storedFileRepository
                .save(StoredFile.of(admin, "documents/a.pdf", "안내.pdf", "application/pdf", 1));

        mockMvc
                .perform(
                        json(post("/admin/boards"), adminBody(Map.of("fileIds", List.of(file.getId()))))
                                .cookie(adminToken)
                )
                .andExpect(status().isCreated())
                .andDo(
                        document(
                                "board/admin-create-board",
                                requestFields(
                                        fieldWithPath("type").description("NOTICE, ARCHIVE, STORY, LIFE, CONSULT"),
                                        fieldWithPath("title").description("제목"),
                                        fieldWithPath("content").description("본문 HTML"),
                                        optional("publishedAt", "발행 시각. 없으면 임시저장, 미래면 예약 발행"),
                                        fieldWithPath("fileIds").description("첨부파일 ID 목록"),
                                        optional("slug", "주소 (공개 게시판만)"),
                                        optional("metaTitle", "검색 제목"),
                                        optional("metaDescription", "검색 설명"),
                                        optional("ogImage", "공유 이미지 주소")
                                ),
                                ApiDocumentUtils.dataFields(fieldWithPath("id").description("글 ID"))
                        )
                );
        mockMvc
                .perform(get("/boards/slugs/{slug}", "공지-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.files[0].url").value(containsString("X-Amz-Signature")));
        mockMvc
                .perform(json(post("/admin/boards"), adminBody(Map.of())).cookie(adminToken))
                .andExpect(status().isConflict());
        mockMvc
                .perform(json(post("/admin/boards"), adminBody(Map.of("type", "ARCHIVE"))).cookie(adminToken))
                .andExpect(status().isBadRequest());

        long id = boardRepository.findBySlug("공지-1").orElseThrow().getId();
        Map<String, Object> draft = adminBody(Map.of());
        draft.put("publishedAt", null);
        mockMvc.perform(json(put("/admin/boards/{id}", id), draft).cookie(adminToken)).andExpect(status().isOk());
        mockMvc.perform(get("/boards/{id}", id)).andExpect(status().isNotFound());
        mockMvc
                .perform(get("/admin/boards").queryParam("type", "NOTICE").cookie(adminToken))
                .andExpect(jsonPath("$.data.length()").value(1));
        assertThat(storedFileRepository.findAll()).isEmpty();

        mockMvc.perform(delete("/admin/boards/{id}", id).cookie(adminToken)).andExpect(status().isOk());
        assertThat(boardRepository.findAll()).isEmpty();
    }

    private Board save(User user, BoardType type) {
        return boardRepository.save(Board.ofMember(user, type, "제목", "본문", Instant.now().minusSeconds(60)));
    }

    private static Map<String, Object> adminBody(Map<String, ?> overrides) {
        Map<String, Object> body = new HashMap<>();
        body.put("type", "NOTICE");
        body.put("title", "공지");
        body.put("content", "<p>본문</p>");
        body.put("publishedAt", Instant.now().minusSeconds(60).toString());
        body.put("fileIds", List.of());
        body.put("slug", "공지-1");
        body.putAll(overrides);
        return body;
    }

    private static FieldDescriptor optional(String path, String description) {
        return fieldWithPath(path).type(JsonFieldType.STRING).description(description).optional();
    }
}
