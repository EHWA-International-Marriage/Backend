package com.ewha.backend.api.board.dto.request;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.ewha.backend.entity.board.BoardType;

/**
 * 등록과 수정에 함께 쓴다. 수정할 때 type은 바뀌지 않는다.
 *
 * @param publishedAt null이면 임시저장, 미래면 예약 발행
 * @param slug        공개 게시판에만 쓸 수 있다
 */
public record SaveAdminBoardReq(
        @NotNull(message = "게시판을 선택해주세요.") BoardType type,
        @NotBlank(message = "제목을 입력해주세요.") @Size(max = 200, message = "200자 이하로 입력해주세요.") String title,
        @NotBlank(message = "내용을 입력해주세요.") @Size(max = 100_000, message = "내용이 너무 깁니다.") String content,
        Instant publishedAt,
        @NotNull(message = "첨부파일 목록을 보내주세요.") List<@NotNull Long> fileIds,
        String slug,
        @Size(max = 100, message = "100자 이하로 입력해주세요.") String metaTitle,
        @Size(max = 200, message = "200자 이하로 입력해주세요.") String metaDescription,
        @Pattern(regexp = "https://.+", message = "https 주소를 입력해주세요.") @Size(
                max = 500, message = "500자 이하로 입력해주세요."
        ) String ogImage
) {
}
