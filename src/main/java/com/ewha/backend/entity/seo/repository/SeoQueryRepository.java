package com.ewha.backend.entity.seo.repository;

import static com.ewha.backend.entity.board.QBoard.board;
import static com.ewha.backend.entity.seo.QSlugHistory.slugHistory;
import static com.ewha.backend.entity.showcase.QShowcase.showcase;

import java.time.Instant;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import com.ewha.backend.entity.board.BoardType;
import com.ewha.backend.entity.seo.SlugTarget;
import com.ewha.backend.entity.showcase.ShowcaseType;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;

/**
 * 검색에 노출되는 글(발행됐고 slug가 있는 공개 글)을 조회한다.
 */
@Repository
@RequiredArgsConstructor
public class SeoQueryRepository {

    private final JPAQueryFactory queryFactory;

    public List<ShowcaseContent> findShowcases(Instant now) {
        return queryFactory
                .select(
                        Projections
                                .constructor(
                                        ShowcaseContent.class,
                                        showcase.type,
                                        showcase.slug,
                                        showcase.publishedAt,
                                        showcase.updatedAt
                                )
                )
                .from(showcase)
                .where(showcase.publishedAt.loe(now))
                .orderBy(showcase.id.asc())
                .fetch();
    }

    public List<BoardContent> findBoards(Instant now) {
        return queryFactory
                .select(
                        Projections
                                .constructor(
                                        BoardContent.class,
                                        board.type,
                                        board.slug,
                                        board.publishedAt,
                                        board.updatedAt
                                )
                )
                .from(board)
                .where(board.type.in(BoardType.openTypes()), board.slug.isNotNull(), board.publishedAt.loe(now))
                .orderBy(board.id.asc())
                .fetch();
    }

    public List<ShowcaseRedirect> findShowcaseRedirects(Instant now) {
        return queryFactory
                .select(Projections.constructor(ShowcaseRedirect.class, showcase.type, slugHistory.slug, showcase.slug))
                .from(slugHistory)
                .join(showcase)
                .on(showcase.id.eq(slugHistory.targetId))
                .where(slugHistory.targetType.eq(SlugTarget.SHOWCASE), showcase.publishedAt.loe(now))
                .fetch();
    }

    public List<BoardRedirect> findBoardRedirects(Instant now) {
        return queryFactory
                .select(Projections.constructor(BoardRedirect.class, board.type, slugHistory.slug, board.slug))
                .from(slugHistory)
                .join(board)
                .on(board.id.eq(slugHistory.targetId))
                .where(
                        slugHistory.targetType.eq(SlugTarget.BOARD),
                        board.slug.isNotNull(),
                        board.publishedAt.loe(now)
                )
                .fetch();
    }

    public record ShowcaseContent(
            ShowcaseType type,
            String slug,
            Instant publishedAt,
            Instant updatedAt
    ) {
    }

    public record BoardContent(
            BoardType type,
            String slug,
            Instant publishedAt,
            Instant updatedAt
    ) {
    }

    public record ShowcaseRedirect(
            ShowcaseType type,
            String oldSlug,
            String newSlug
    ) {
    }

    public record BoardRedirect(
            BoardType type,
            String oldSlug,
            String newSlug
    ) {
    }
}
