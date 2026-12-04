package com.ewha.backend.entity.admin.repository;

import static com.ewha.backend.entity.admin.QAdminLog.adminLog;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.admin.AdminLog;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;

@Repository
@RequiredArgsConstructor
public class AdminLogQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 최신순 목록. null인 조건은 적용하지 않는다.
     */
    public Page<AdminLog> search(Long userId, AdminAction action, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (userId != null) {
            where.and(adminLog.user.id.eq(userId));
        }
        if (action != null) {
            where.and(adminLog.action.eq(action));
        }
        List<AdminLog> content = queryFactory
                .selectFrom(adminLog)
                .join(adminLog.user)
                .fetchJoin()
                .where(where)
                .orderBy(adminLog.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        return PageableExecutionUtils
                .getPage(
                        content,
                        pageable,
                        () -> queryFactory.select(adminLog.count()).from(adminLog).where(where).fetchOne()
                );
    }
}
