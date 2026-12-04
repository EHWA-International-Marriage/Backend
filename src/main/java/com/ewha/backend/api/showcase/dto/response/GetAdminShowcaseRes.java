package com.ewha.backend.api.showcase.dto.response;

import java.time.Instant;
import java.util.List;

import com.ewha.backend.api.file.dto.response.FileRes;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;

/**
 * 수정 화면용. 저장된 값을 그대로 보여준다.
 */
public record GetAdminShowcaseRes(
        long id,
        ShowcaseType type,
        Country country,
        String visaType,
        String title,
        String summary,
        String content,
        String result,
        Instant publishedAt,
        List<FileRes> files,
        String slug,
        String metaTitle,
        String metaDescription,
        String ogImage
) {

    public static GetAdminShowcaseRes of(Showcase showcase, List<FileRes> files) {
        return new GetAdminShowcaseRes(
                showcase.getId(),
                showcase.getType(),
                showcase.getCountry(),
                showcase.getVisaType(),
                showcase.getTitle(),
                showcase.getSummary(),
                showcase.getContent(),
                showcase.getResult(),
                showcase.getPublishedAt(),
                files,
                showcase.getSlug(),
                showcase.getSeo().getMetaTitle(),
                showcase.getSeo().getMetaDescription(),
                showcase.getSeo().getOgImage()
        );
    }
}
