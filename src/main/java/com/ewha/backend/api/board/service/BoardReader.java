package com.ewha.backend.api.board.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.board.dto.response.CommentRes;
import com.ewha.backend.api.board.dto.response.GetBoardListRes;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.repository.CommentRepository;
import com.ewha.backend.entity.board.repository.CommentRepository.CommentCount;

/**
 * 회원용·관리자용 서비스가 함께 쓰는 조회.
 */
@Component
@RequiredArgsConstructor
class BoardReader {

    private final CommentRepository commentRepository;

    Page<GetBoardListRes> toListRes(Page<Board> boards) {
        Map<Long, Long> counts = commentRepository
                .countByBoardIds(boards.getContent().stream().map(Board::getId).toList())
                .stream()
                .collect(Collectors.toMap(CommentCount::getBoardId, CommentCount::getCount));
        return boards.map(board -> GetBoardListRes.of(board, counts.getOrDefault(board.getId(), 0L)));
    }

    List<CommentRes> getComments(long boardId) {
        Long userId = JwtAuthentication.findUserId().orElse(null);
        return commentRepository
                .findAllByBoardIdOrderById(boardId)
                .stream()
                .map(comment -> CommentRes.of(comment, userId))
                .toList();
    }
}
