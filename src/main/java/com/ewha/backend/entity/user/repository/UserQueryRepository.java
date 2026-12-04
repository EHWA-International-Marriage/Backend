package com.ewha.backend.entity.user.repository;

import static com.ewha.backend.entity.user.QUser.user;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;

@Repository
@RequiredArgsConstructor
public class UserQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 최근 가입순 목록. null인 조건은 적용하지 않는다.
     *
     * @param keyword   아이디나 이름의 일부
     * @param phoneHash keyword를 휴대폰 번호로 본 해시
     */
    public Page<User> search(String keyword, String phoneHash, UserStatus status, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (keyword != null) {
            where
                    .and(
                            user.loginId
                                    .contains(keyword)
                                    .or(user.name.contains(keyword))
                                    .or(user.phoneHash.eq(phoneHash))
                    );
        }
        if (status != null) {
            where.and(user.status.eq(status));
        }
        List<User> content = queryFactory
                .selectFrom(user)
                .where(where)
                .orderBy(user.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        return PageableExecutionUtils
                .getPage(
                        content,
                        pageable,
                        () -> queryFactory.select(user.count()).from(user).where(where).fetchOne()
                );
    }
}
