package com.ewha.backend.api.showcase.dto.request;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.ShowcaseType;

/**
 * 등록과 수정에 함께 쓴다. 수정할 때 type은 바뀌지 않는다.
 *
 * @param publishedAt null이면 임시저장, 미래면 예약 발행
 * @param fileIds     사진 순서. 첫 번째가 대표 이미지
 */
public record SaveShowcaseReq(
        @NotNull(message = "종류를 선택해주세요.") ShowcaseType type,
        @NotNull(message = "국가를 선택해주세요.") Country country,
        @Size(max = 20, message = "20자 이하로 입력해주세요.") String visaType,
        @NotBlank(message = "제목을 입력해주세요.") @Size(max = 200, message = "200자 이하로 입력해주세요.") String title,
        @NotBlank(message = "요약을 입력해주세요.") @Size(max = 500, message = "500자 이하로 입력해주세요.") String summary,
        @NotBlank(message = "내용을 입력해주세요.") @Size(max = 100_000, message = "내용이 너무 깁니다.") String content,
        @Size(max = 200, message = "200자 이하로 입력해주세요.") String result,
        Instant publishedAt,
        @NotNull(message = "사진 목록을 보내주세요.") List<@NotNull Long> fileIds,
        @NotBlank(message = "주소를 입력해주세요.") String slug,
        @Size(max = 100, message = "100자 이하로 입력해주세요.") String metaTitle,
        @Size(max = 200, message = "200자 이하로 입력해주세요.") String metaDescription,
        @Pattern(regexp = "https://.+", message = "https 주소를 입력해주세요.") @Size(
                max = 500, message = "500자 이하로 입력해주세요."
        ) String ogImage
) {
}
