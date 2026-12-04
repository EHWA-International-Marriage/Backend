package com.ewha.backend.api.seo.service;

import java.nio.charset.StandardCharsets;

import org.springframework.web.util.UriUtils;

import com.ewha.backend.entity.board.BoardType;
import com.ewha.backend.entity.showcase.ShowcaseType;

/**
 * 프론트 사이트에서 글을 보는 경로.
 */
public final class ContentPath {

    private ContentPath() {
    }

    public static String of(ShowcaseType type, String slug) {
        return build(type == ShowcaseType.CASE ? "cases" : "couples", slug);
    }

    public static String of(BoardType type, String slug) {
        return build(type == BoardType.NOTICE ? "notice" : "community", slug);
    }

    private static String build(String prefix, String slug) {
        return "/" + prefix + "/" + UriUtils.encodePathSegment(slug, StandardCharsets.UTF_8) + "/";
    }
}
