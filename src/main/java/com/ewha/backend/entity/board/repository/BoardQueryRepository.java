package com.ewha.backend.entity.board.repository;

import static com.ewha.backend.entity.board.QBoard.board;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.BoardType;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;

@Repository
@RequiredArgsConstructor
public class BoardQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 발행된 글만 발행일순으로.
     *
     * @param userId null이 아니면 그 회원이 쓴 글만
     */
    public Page<Board> searchPublished(
            Collection<BoardType> types,
            Long userId,
            String keyword,
            Instant now,
            Pageable pageable
    ) {
        BooleanBuilder where = new BooleanBuilder(board.type.in(types)).and(board.publishedAt.loe(now));
        if (userId != null) {
            where.and(board.user.id.eq(userId));
        }
        return search(where, keyword, pageable, board.publishedAt.desc(), board.id.desc());
    }

    /**
     * 임시저장·예약 글을 포함해 등록순으로.
     */
    public Page<Board> searchAll(BoardType type, String keyword, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (type != null) {
            where.and(board.type.eq(type));
        }
        return search(where, keyword, pageable, board.id.desc());
    }

    private Page<Board> search(
            BooleanBuilder where,
            String keyword,
            Pageable pageable,
            OrderSpecifier<?>... orders
    ) {
        if (StringUtils.hasText(keyword)) {
            where.and(board.title.contains(keyword.strip()));
        }
        List<Board> content = queryFactory
                .selectFrom(board)
                .join(board.user)
                .fetchJoin()
                .where(where)
                .orderBy(orders)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        return PageableExecutionUtils
                .getPage(
                        content,
                        pageable,
                        () -> queryFactory.select(board.count()).from(board).where(where).fetchOne()
                );
    }
}
