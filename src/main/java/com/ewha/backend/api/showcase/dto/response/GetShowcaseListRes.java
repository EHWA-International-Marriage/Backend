package com.ewha.backend.api.showcase.dto.response;

import java.time.Instant;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;

/**
 * @param thumbnailUrl 사진이 없으면 null
 */
public record GetShowcaseListRes(
        ShowcaseType type,
        Country country,
        String visaType,
        String title,
        String summary,
        String result,
        String slug,
        String thumbnailUrl,
        Instant publishedAt
) {

    public static GetShowcaseListRes of(Showcase showcase, String thumbnailUrl) {
        return new GetShowcaseListRes(
                showcase.getType(),
                showcase.getCountry(),
                showcase.getVisaType(),
                showcase.getTitle(),
                showcase.getSummary(),
                showcase.getResult(),
                showcase.getSlug(),
                thumbnailUrl,
                showcase.getPublishedAt()
        );
    }
}
