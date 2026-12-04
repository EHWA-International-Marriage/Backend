package com.ewha.backend.api.board.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import com.ewha.backend.api.file.dto.response.FileRes;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;

/**
 * 비어 있는 SEO 항목은 제목과 본문으로 채운다.
 *
 * @param mine 내가 쓴 글인지
 */
public record GetBoardRes(
        long id,
        BoardType type,
        String title,
        String content,
        String writer,
        boolean mine,
        List<FileRes> files,
        List<CommentRes> comments,
        String slug,
        String metaTitle,
        String metaDescription,
        String ogImage,
        Instant publishedAt,
        Instant updatedAt
) {

    private static final int DESCRIPTION_LENGTH = 200;

    /**
     * @param text   태그를 뺀 본문
     * @param userId 로그인하지 않았으면 null
     */
    public static GetBoardRes of(
            Board board,
            String text,
            List<FileRes> files,
            List<CommentRes> comments,
            Long userId
    ) {
        return new GetBoardRes(
                board.getId(),
                board.getType(),
                board.getTitle(),
                board.getContent(),
                WriterName.of(board.getUser()),
                userId != null && board.isWrittenBy(userId),
                files,
                comments,
                board.getSlug(),
                Objects.requireNonNullElse(board.getSeo().getMetaTitle(), board.getTitle()),
                Objects
                        .requireNonNullElse(
                                board.getSeo().getMetaDescription(),
                                text.substring(0, Math.min(DESCRIPTION_LENGTH, text.length()))
                        ),
                board.getSeo().getOgImage(),
                board.getPublishedAt(),
                board.getUpdatedAt()
        );
    }
}
