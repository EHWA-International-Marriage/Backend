package com.ewha.backend.api.board.dto.response;

import java.time.Instant;

import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;

/**
 * @param publishedAt 관리자 목록에서는 null이면 임시저장, 미래면 예약 발행
 */
public record GetBoardListRes(
        long id,
        BoardType type,
        String title,
        String writer,
        String slug,
        long commentCount,
        Instant publishedAt
) {

    public static GetBoardListRes of(Board board, long commentCount) {
        return new GetBoardListRes(
                board.getId(),
                board.getType(),
                board.getTitle(),
                WriterName.of(board.getUser()),
                board.getSlug(),
                commentCount,
                board.getPublishedAt()
        );
    }
}
