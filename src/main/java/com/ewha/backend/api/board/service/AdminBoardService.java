package com.ewha.backend.api.board.service;

import java.time.Clock;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend._core.exception.DuplicateException;
import com.ewha.backend._core.infrastructure.html.HtmlSanitizer;
import com.ewha.backend.api.admin.service.AdminLogService;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.board.dto.request.SaveAdminBoardReq;
import com.ewha.backend.api.board.dto.response.GetAdminBoardRes;
import com.ewha.backend.api.board.dto.response.GetBoardListRes;
import com.ewha.backend.api.file.service.FileService;
import com.ewha.backend.api.seo.service.SlugService;
import com.ewha.backend.entity._common.SeoMeta;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;
import com.ewha.backend.entity.board.repository.BoardQueryRepository;
import com.ewha.backend.entity.board.repository.BoardRepository;
import com.ewha.backend.entity.seo.SlugTarget;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminBoardService {

    private final BoardRepository      boardRepository;
    private final BoardQueryRepository boardQueryRepository;
    private final UserRepository       userRepository;
    private final BoardReader          boardReader;
    private final BoardService         boardService;
    private final FileService          fileService;
    private final SlugService          slugService;
    private final AdminLogService      adminLogService;
    private final HtmlSanitizer        htmlSanitizer;
    private final Clock                clock;

    public Page<GetBoardListRes> searchBoards(BoardType type, String keyword, Pageable pageable) {
        return boardReader.toListRes(boardQueryRepository.searchAll(type, keyword, pageable));
    }

    // 상담 글은 조회 기록을 저장하므로 쓰기 트랜잭션
    @Transactional
    public GetAdminBoardRes getBoard(long id) {
        Board board = boardRepository.getById(id);
        if (board.getType() == BoardType.CONSULT) {
            adminLogService.record(AdminAction.BOARD_READ, id);
        }
        return GetAdminBoardRes.of(board, fileService.getBoardFiles(id), boardReader.getComments(id));
    }

    @Transactional
    public long createBoard(SaveAdminBoardReq req) {
        String slug = normalizeSlug(req.slug(), req.type(), null);
        Board board = boardRepository
                .save(
                        Board
                                .of(
                                        userRepository.getReferenceById(JwtAuthentication.getUserId()),
                                        req.type(),
                                        req.title(),
                                        htmlSanitizer.sanitizeAdmin(req.content()),
                                        req.publishedAt(),
                                        slug,
                                        seoOf(req)
                                )
                );
        slugService.change(SlugTarget.BOARD, board.getId(), null, slug);
        fileService.replaceBoardFiles(board, req.fileIds());
        adminLogService.record(AdminAction.BOARD_CREATE, board.getId());
        boardService.publishChange(board, false);
        return board.getId();
    }

    @Transactional
    public void updateBoard(long id, SaveAdminBoardReq req) {
        Board board = boardRepository.getById(id);
        boolean wasPublished = board.isPublished(clock.instant());
        String slug = normalizeSlug(req.slug(), board.getType(), id);
        slugService.change(SlugTarget.BOARD, id, board.getSlug(), slug);
        board.update(req.title(), htmlSanitizer.sanitizeAdmin(req.content()));
        board.publish(req.publishedAt(), slug, seoOf(req));
        fileService.replaceBoardFiles(board, req.fileIds());
        adminLogService.record(AdminAction.BOARD_UPDATE, id);
        boardService.publishChange(board, wasPublished);
    }

    @Transactional
    public void deleteBoard(long id) {
        boardService.delete(boardRepository.getById(id));
        adminLogService.record(AdminAction.BOARD_DELETE, id);
    }

    private String normalizeSlug(String rawSlug, BoardType type, Long id) {
        if (!StringUtils.hasText(rawSlug)) {
            return null;
        }
        if (!type.isOpen()) {
            throw new BadRequestException("공개 게시판의 글에만 주소를 지정할 수 있습니다.");
        }
        String slug = slugService.normalize(rawSlug);
        boardRepository.findBySlug(slug).filter(board -> !board.getId().equals(id)).ifPresent(board -> {
            throw new DuplicateException("주소");
        });
        return slug;
    }

    private static SeoMeta seoOf(SaveAdminBoardReq req) {
        return SeoMeta.of(req.metaTitle(), req.metaDescription(), req.ogImage());
    }
}
