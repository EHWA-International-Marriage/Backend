package com.ewha.backend.entity.showcase.repository;

import static com.ewha.backend.entity.showcase.QShowcase.showcase;

import java.time.Instant;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;

@Repository
@RequiredArgsConstructor
public class ShowcaseQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 공개된 글만 발행일순으로.
     */
    public Page<Showcase> searchPublished(ShowcaseType type, Country country, Instant now, Pageable pageable) {
        return search(
                condition(type, country).and(showcase.publishedAt.loe(now)),
                pageable,
                showcase.publishedAt.desc(),
                showcase.id.desc()
        );
    }

    /**
     * 임시저장·예약 글을 포함해 등록순으로.
     */
    public Page<Showcase> searchAll(ShowcaseType type, Country country, Pageable pageable) {
        return search(condition(type, country), pageable, showcase.id.desc());
    }

    private Page<Showcase> search(BooleanBuilder where, Pageable pageable, OrderSpecifier<?>... orders) {
        List<Showcase> content = queryFactory
                .selectFrom(showcase)
                .where(where)
                .orderBy(orders)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        return PageableExecutionUtils
                .getPage(
                        content,
                        pageable,
                        () -> queryFactory.select(showcase.count()).from(showcase).where(where).fetchOne()
                );
    }

    private static BooleanBuilder condition(ShowcaseType type, Country country) {
        BooleanBuilder where = new BooleanBuilder();
        if (type != null) {
            where.and(showcase.type.eq(type));
        }
        if (country != null) {
            where.and(showcase.country.eq(country));
        }
        return where;
    }
}
