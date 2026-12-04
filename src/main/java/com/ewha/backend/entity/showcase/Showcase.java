package com.ewha.backend.entity.showcase;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend.entity._common.BaseTimeEntity;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity._common.SeoMeta;

@Entity
@Getter
@Table(name = "showcases", indexes = @Index(columnList = "type, published_at"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Showcase extends BaseTimeEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private ShowcaseType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private Country country;

    @Column(length = 20)
    private String visaType;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(nullable = false, columnDefinition = "mediumtext")
    private String content;

    @Column(length = 200)
    private String result;

    // null이면 임시저장, 미래면 예약 발행
    private Instant publishedAt;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Embedded
    private SeoMeta seo;

    private Showcase(
            ShowcaseType type,
            Country country,
            String visaType,
            String title,
            String summary,
            String content,
            String result,
            Instant publishedAt,
            String slug,
            SeoMeta seo
    ) {
        this.type = type;
        update(country, visaType, title, summary, content, result, publishedAt, slug, seo);
    }

    public static Showcase of(
            ShowcaseType type,
            Country country,
            String visaType,
            String title,
            String summary,
            String content,
            String result,
            Instant publishedAt,
            String slug,
            SeoMeta seo
    ) {
        return new Showcase(type, country, visaType, title, summary, content, result, publishedAt, slug, seo);
    }

    public void update(
            Country country,
            String visaType,
            String title,
            String summary,
            String content,
            String result,
            Instant publishedAt,
            String slug,
            SeoMeta seo
    ) {
        this.country = country;
        this.visaType = visaType;
        this.title = title;
        this.summary = summary;
        this.content = content;
        this.result = result;
        this.publishedAt = publishedAt;
        this.slug = slug;
        this.seo = seo;
    }

    public boolean isPublished(Instant now) {
        return publishedAt != null && !publishedAt.isAfter(now);
    }

    public SeoMeta getSeo() {
        return seo == null ? SeoMeta.EMPTY : seo;
    }
}
