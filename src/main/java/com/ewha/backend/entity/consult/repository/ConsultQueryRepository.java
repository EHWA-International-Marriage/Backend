package com.ewha.backend.entity.consult.repository;

import static com.ewha.backend.entity.consult.QConsult.consult;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.ConsultStatus;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;

@Repository
@RequiredArgsConstructor
public class ConsultQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 최신순 목록. null인 조건은 적용하지 않는다.
     */
    public Page<Consult> search(Long userId, ConsultStatus status, Country country, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (userId != null) {
            where.and(consult.user.id.eq(userId));
        }
        if (status != null) {
            where.and(consult.status.eq(status));
        }
        if (country != null) {
            where.and(consult.country.eq(country));
        }
        List<Consult> content = queryFactory
                .selectFrom(consult)
                .where(where)
                .orderBy(consult.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        return PageableExecutionUtils
                .getPage(
                        content,
                        pageable,
                        () -> queryFactory.select(consult.count()).from(consult).where(where).fetchOne()
                );
    }
}
