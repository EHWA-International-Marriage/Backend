package com.ewha.backend.api.showcase.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import com.ewha.backend.api.file.dto.response.FileRes;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity._common.SeoMeta;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;

/**
 * 공개 상세. 비어 있는 SEO 항목은 제목, 요약, 대표 이미지로 채운다.
 */
public record GetShowcaseRes(
        ShowcaseType type,
        Country country,
        String visaType,
        String title,
        String summary,
        String content,
        String result,
        List<String> images,
        String slug,
        String metaTitle,
        String metaDescription,
        String ogImage,
        Instant publishedAt,
        Instant updatedAt
) {

    private static final int DESCRIPTION_LENGTH = 200;

    public static GetShowcaseRes of(Showcase showcase, List<FileRes> files) {
        SeoMeta seo = showcase.getSeo();
        List<String> images = files.stream().map(FileRes::url).toList();
        String summary = showcase.getSummary();
        return new GetShowcaseRes(
                showcase.getType(),
                showcase.getCountry(),
                showcase.getVisaType(),
                showcase.getTitle(),
                summary,
                showcase.getContent(),
                showcase.getResult(),
                images,
                showcase.getSlug(),
                Objects.requireNonNullElse(seo.getMetaTitle(), showcase.getTitle()),
                Objects
                        .requireNonNullElse(
                                seo.getMetaDescription(),
                                summary.substring(0, Math.min(DESCRIPTION_LENGTH, summary.length()))
                        ),
                seo.getOgImage() != null || images.isEmpty() ? seo.getOgImage() : images.get(0),
                showcase.getPublishedAt(),
                showcase.getUpdatedAt()
        );
    }
}
