package com.ewha.backend.entity.board;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend.entity._common.BaseTimeEntity;
import com.ewha.backend.entity._common.SeoMeta;
import com.ewha.backend.entity.user.User;

@Entity
@Getter
@Table(name = "boards", indexes = @Index(columnList = "type, published_at"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Board extends BaseTimeEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private BoardType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "mediumtext")
    private String content;

    // null이면 임시저장, 미래면 예약 발행
    private Instant publishedAt;

    // 관리자가 지정한 공개 글에만 있다
    @Column(unique = true, length = 100)
    private String slug;

    @Embedded
    private SeoMeta seo;

    private Board(
            User user,
            BoardType type,
            String title,
            String content,
            Instant publishedAt,
            String slug,
            SeoMeta seo
    ) {
        this.user = user;
        this.type = type;
        this.title = title;
        this.content = content;
        this.publishedAt = publishedAt;
        this.slug = slug;
        this.seo = seo;
    }

    public static Board of(
            User user,
            BoardType type,
            String title,
            String content,
            Instant publishedAt,
            String slug,
            SeoMeta seo
    ) {
        return new Board(user, type, title, content, publishedAt, slug, seo);
    }

    /**
     * 회원이 쓴 글. 바로 발행한다.
     */
    public static Board ofMember(User user, BoardType type, String title, String content, Instant now) {
        return new Board(user, type, title, content, now, null, SeoMeta.EMPTY);
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public void publish(Instant publishedAt, String slug, SeoMeta seo) {
        this.publishedAt = publishedAt;
        this.slug = slug;
        this.seo = seo;
    }

    public boolean isPublished(Instant now) {
        return publishedAt != null && !publishedAt.isAfter(now);
    }

    public boolean isWrittenBy(long userId) {
        return user.getId() == userId;
    }

    public SeoMeta getSeo() {
        return seo == null ? SeoMeta.EMPTY : seo;
    }
}
