package com.ewha.backend.entity._common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 검색 결과에 보일 정보. 비어 있으면 글의 제목과 내용을 쓴다.
 */
@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SeoMeta {

    public static final SeoMeta EMPTY = new SeoMeta();

    @Column(length = 100)
    private String metaTitle;

    @Column(length = 200)
    private String metaDescription;

    @Column(length = 500)
    private String ogImage;

    private SeoMeta(String metaTitle, String metaDescription, String ogImage) {
        this.metaTitle = metaTitle;
        this.metaDescription = metaDescription;
        this.ogImage = ogImage;
    }

    public static SeoMeta of(String metaTitle, String metaDescription, String ogImage) {
        return new SeoMeta(metaTitle, metaDescription, ogImage);
    }
}
