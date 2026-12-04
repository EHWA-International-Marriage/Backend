package com.ewha.backend.api.board.service;

import java.text.Normalizer;
import java.time.Clock;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.exception.ForbiddenException;
import com.ewha.backend._core.infrastructure.html.HtmlSanitizer;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.board.dto.request.PostBoardReq;
import com.ewha.backend.api.board.dto.request.UpdateBoardReq;
import com.ewha.backend.api.board.dto.response.GetBoardListRes;
import com.ewha.backend.api.board.dto.response.GetBoardRes;
import com.ewha.backend.api.file.service.FileService;
import com.ewha.backend.api.seo.event.ContentChangedEvent;
import com.ewha.backend.api.seo.service.ContentPath;
import com.ewha.backend.api.seo.service.SlugService;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;
import com.ewha.backend.entity.board.exception.NotFoundBoardException;
import com.ewha.backend.entity.board.repository.BoardQueryRepository;
import com.ewha.backend.entity.board.repository.BoardRepository;
import com.ewha.backend.entity.board.repository.CommentRepository;
import com.ewha.backend.entity.seo.SlugTarget;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {

    private final BoardRepository           boardRepository;
    private final BoardQueryRepository      boardQueryRepository;
    private final CommentRepository         commentRepository;
    private final UserRepository            userRepository;
    private final BoardReader               boardReader;
    private final FileService               fileService;
    private final SlugService               slugService;
    private final HtmlSanitizer             htmlSanitizer;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock                     clock;

    /**
     * 공개 게시판 목록. type이 null이면 공개 게시판 전체.
     */
    public Page<GetBoardListRes> searchOpenBoards(BoardType type, String keyword, Pageable pageable) {
        if (type != null && !type.isOpen()) {
            throw new NotFoundBoardException();
        }
        List<BoardType> types = type == null ? BoardType.openTypes() : List.of(type);
        return boardReader
                .toListRes(boardQueryRepository.searchPublished(types, null, keyword, clock.instant(), pageable));
    }

    /**
     * 자료실은 전체, 상담게시판은 내 글만.
     */
    public Page<GetBoardListRes> searchMemberBoards(BoardType type, Pageable pageable) {
        if (type.isOpen()) {
            throw new NotFoundBoardException();
        }
        Long userId = type == BoardType.CONSULT ? JwtAuthentication.getUserId() : null;
        return boardReader
                .toListRes(
                        boardQueryRepository.searchPublished(List.of(type), userId, null, clock.instant(), pageable)
                );
    }

    public GetBoardRes getOpenBoard(long id) {
        return getOpenBoard(boardRepository.getById(id));
    }

    public GetBoardRes getOpenBoard(String slug) {
        return getOpenBoard(boardRepository.getBySlug(Normalizer.normalize(slug, Normalizer.Form.NFC)));
    }

    public GetBoardRes getMemberBoard(long id) {
        return toRes(getReadable(id));
    }

    @Transactional
    public long createBoard(PostBoardReq req) {
        if (!req.type().isMemberWritable()) {
            throw new ForbiddenException();
        }
        return boardRepository
                .save(
                        Board
                                .ofMember(
                                        userRepository.getReferenceById(JwtAuthentication.getUserId()),
                                        req.type(),
                                        req.title(),
                                        htmlSanitizer.sanitizeMember(req.content()),
                                        clock.instant()
                                )
                )
                .getId();
    }

    @Transactional
    public void updateBoard(long id, UpdateBoardReq req) {
        Board board = getMine(id);
        board.update(req.title(), htmlSanitizer.sanitizeMember(req.content()));
        publishChange(board, false);
    }

    @Transactional
    public void deleteBoard(long id) {
        delete(getMine(id));
    }

    /**
     * 글과 함께 댓글, 첨부파일, 이전 주소를 지운다.
     */
    @Transactional
    public void delete(Board board) {
        commentRepository.deleteAllByBoardId(board.getId());
        fileService.replaceBoardFiles(board, List.of());
        slugService.deleteAll(SlugTarget.BOARD, board.getId());
        boardRepository.delete(board);
        publishChange(board, false);
    }

    /**
     * 검색에 노출되는 글이 바뀌었음을 알린다. 주소가 없거나 공개된 적 없는 글은 알리지 않는다.
     */
    void publishChange(Board board, boolean wasPublished) {
        if (board.getSlug() != null && (wasPublished || board.isPublished(clock.instant()))) {
            eventPublisher.publishEvent(ContentChangedEvent.of(ContentPath.of(board.getType(), board.getSlug())));
        }
    }

    /**
     * 로그인한 회원이 읽을 수 있는 글. 볼 수 없는 글은 있는지도 알 수 없게 404로 응답한다.
     */
    Board getReadable(long id) {
        Board board = boardRepository.getById(id);
        boolean readable = board.isPublished(clock.instant()) && (board.getType() != BoardType.CONSULT || board
                .isWrittenBy(JwtAuthentication.getUserId()));
        if (!readable) {
            throw new NotFoundBoardException();
        }
        return board;
    }

    private Board getMine(long id) {
        Board board = getReadable(id);
        // 관리자 게시판의 글은 관리자 API로만 고친다
        if (!board.isWrittenBy(JwtAuthentication.getUserId()) || !board.getType().isMemberWritable()) {
            throw new ForbiddenException();
        }
        return board;
    }

    private GetBoardRes getOpenBoard(Board board) {
        if (!board.getType().isOpen() || !board.isPublished(clock.instant())) {
            throw new NotFoundBoardException();
        }
        return toRes(board);
    }

    private GetBoardRes toRes(Board board) {
        return GetBoardRes
                .of(
                        board,
                        htmlSanitizer.toText(board.getContent()),
                        fileService.getBoardFiles(board.getId()),
                        boardReader.getComments(board.getId()),
                        JwtAuthentication.findUserId().orElse(null)
                );
    }
}
