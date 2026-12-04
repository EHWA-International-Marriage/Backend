package com.ewha.backend.api.showcase.dto.response;

import java.time.Instant;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;

/**
 * @param publishedAt null이면 임시저장, 미래면 예약 발행
 */
public record GetAdminShowcaseListRes(
        long id,
        ShowcaseType type,
        Country country,
        String title,
        String slug,
        Instant publishedAt,
        Instant createdAt
) {

    public static GetAdminShowcaseListRes from(Showcase showcase) {
        return new GetAdminShowcaseListRes(
                showcase.getId(),
                showcase.getType(),
                showcase.getCountry(),
                showcase.getTitle(),
                showcase.getSlug(),
                showcase.getPublishedAt(),
                showcase.getCreatedAt()
        );
    }
}
