package com.ewha.backend.api.board.dto.response;

import java.time.Instant;

import com.ewha.backend.entity.board.Comment;

/**
 * @param mine 내가 쓴 댓글인지
 */
public record CommentRes(
        long id,
        String writer,
        String content,
        boolean mine,
        Instant createdAt
) {

    /**
     * @param userId 로그인하지 않았으면 null
     */
    public static CommentRes of(Comment comment, Long userId) {
        return new CommentRes(
                comment.getId(),
                WriterName.of(comment.getUser()),
                comment.getContent(),
                userId != null && comment.isWrittenBy(userId),
                comment.getCreatedAt()
        );
    }
}
