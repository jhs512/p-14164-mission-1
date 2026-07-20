package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.entity.QMember;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public long qCount() {
        return  Objects.requireNonNullElse(
                queryFactory.select(QMember.member.count()).from(QMember.member).fetchOne(),
                0L
        );
    }

    @Override
    public Optional<Member> findQByUsername(String username) {
        QMember member = QMember.member;
        return Optional.ofNullable(queryFactory
                .selectFrom(member)
                .where(member.username.eq(username))
                .fetchOne());
    }

    @Override
    public Page<Member> findQPaged(String kwType, String kw, Pageable pageable) {
        QMember member = QMember.member;
        BooleanExpression condition = switch (kwType == null ? "" : kwType) {
            case "username" -> member.username.contains(kw);
            case "nickname" -> member.nickname.contains(kw);
            default -> member.username.contains(kw).or(member.nickname.contains(kw)); // 예외 클래스 없어서 NPE 회피용으로 넣어둠
        };
        long total = Objects.requireNonNullElse(
                queryFactory.select(member.count()).from(member).where(condition).fetchOne(),
                0L
        );

        Sort.Order order = pageable.getSort().stream().findFirst().orElse(Sort.Order.desc("id"));
        boolean asc = order.isAscending();
        OrderSpecifier<?> orderSpecifier = switch (order.getProperty()) {
            case "id" -> asc ? member.id.asc() : member.id.desc();
            case "username" -> asc ? member.username.asc() : member.username.desc();
            case "nickname" -> asc ? member.nickname.asc() : member.nickname.desc();
            default -> member.id.desc();
        };

        if (total == 0) return new PageImpl<>(List.of(), pageable, total);
        List<Member> content = queryFactory.selectFrom(member)
                .where(condition)
                .orderBy(orderSpecifier)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        return new PageImpl<>(content, pageable, total);
    }
}
