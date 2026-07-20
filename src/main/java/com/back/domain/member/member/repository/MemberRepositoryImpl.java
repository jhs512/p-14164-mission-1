package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.entity.QMember;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public long qCount() {
        QMember member = QMember.member;

        return queryFactory
                .select(member.count())
                .from(member)
                .fetchOne();
    }

    @Override
    public Optional<Member> findQByUsername(String username) {
        QMember member = QMember.member;

        return Optional.ofNullable(
                queryFactory
                        .selectFrom(member)
                        .where(member.username.eq(username))
                        .fetchOne()
        );
    }

    @Override
    public Page<Member> findQPaged(String kwType, String kw, Pageable pageable) {
        QMember member = QMember.member;
        BooleanExpression condition = createSearchCondition(member, kwType, kw);

        List<Member> content = queryFactory
                .selectFrom(member)
                .where(condition)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(getOrderSpecifiers(member, pageable.getSort()))
                .fetch();

        long total = Optional.ofNullable(
                queryFactory
                        .select(member.count())
                        .from(member)
                        .where(condition)
                        .fetchOne()
        ).orElse(0L);

        return new PageImpl<>(content, pageable, total);
    }

    private BooleanExpression createSearchCondition(QMember member, String kwType, String kw) {
        if (kwType == null || kw == null || kw.isBlank()) return null;

        return switch (kwType) {
            case "username" -> member.username.containsIgnoreCase(kw);
            case "nickname" -> member.nickname.containsIgnoreCase(kw);
            case "all" -> member.username.containsIgnoreCase(kw).or(member.nickname.containsIgnoreCase(kw));
            default -> null;
        };
    }

    private OrderSpecifier<?>[] getOrderSpecifiers(QMember member, Sort sort) {
        PathBuilder<Member> pathBuilder = new PathBuilder<>(Member.class, member.getMetadata());

        return sort.stream()
                .map(order -> new OrderSpecifier<Comparable>(
                        order.isAscending() ? Order.ASC : Order.DESC,
                        pathBuilder.getComparable(order.getProperty(), Comparable.class)
                ))
                .toArray(OrderSpecifier[]::new);
    }
}
