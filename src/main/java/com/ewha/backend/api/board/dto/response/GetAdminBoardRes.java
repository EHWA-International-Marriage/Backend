package com.ewha.backend.api.board.dto.response;

import java.time.Instant;
import java.util.List;

import com.ewha.backend.api.file.dto.response.FileRes;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;

/**
 * 관리자 상세·수정 화면용. 저장된 값을 그대로 보여준다.
 */
public record GetAdminBoardRes(
        long id,
        BoardType type,
        long userId,
        String writer,
        String title,
        String content,
        Instant publishedAt,
        List<FileRes> files,
        List<CommentRes> comments,
        String slug,
        String metaTitle,
        String metaDescription,
        String ogImage
) {

    public static GetAdminBoardRes of(Board board, List<FileRes> files, List<CommentRes> comments) {
        return new GetAdminBoardRes(
                board.getId(),
                board.getType(),
                board.getUser().getId(),
                WriterName.of(board.getUser()),
                board.getTitle(),
                board.getContent(),
                board.getPublishedAt(),
                files,
                comments,
                board.getSlug(),
                board.getSeo().getMetaTitle(),
                board.getSeo().getMetaDescription(),
                board.getSeo().getOgImage()
        );
    }
}
