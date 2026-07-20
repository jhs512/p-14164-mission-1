package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;
import java.util.Optional;
import static com.back.domain.member.member.entity.QMember.member;

@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepositoryCustom{
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public long qCount() {

        return jpaQueryFactory
                .select(member.count())
                .from(member)
                .fetchOne();
    }

    @Override
    public Optional<Member> findQByUsername(String username) {

        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(member)
                        .where(member.username.eq(username))
                        .fetchOne()
        );
    }

    @Override
    public Page<Member> findQPaged(String kwType, String kw, Pageable pageable) {
        // BooleanBuilder를 이용한 검색 조건 생성
        BooleanBuilder builder = buildSearchBuilder(kwType, kw);

        // 메인 쿼리 생성
        JPAQuery<Member> query = jpaQueryFactory
                .selectFrom(member)
                .where(builder);

        // 정렬 루프
        for (Sort.Order order : pageable.getSort()) {
            switch (order.getProperty()) {
                case "id" -> query.orderBy(order.isAscending() ? member.id.asc() : member.id.desc());
                case "username" -> query.orderBy(order.isAscending() ? member.username.asc() : member.username.desc());
                case "nickname" -> query.orderBy(order.isAscending() ? member.nickname.asc() : member.nickname.desc());
            }
        }

        // 데이터 목록 조회
        List<Member> results = query
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // Count 쿼리 생성
        JPAQuery<Long> totalQuery = jpaQueryFactory
                .select(member.count())
                .from(member)
                .where(builder);

        // PageableExecutionUtils 리턴
        return PageableExecutionUtils.getPage(results, pageable, totalQuery::fetchOne);
    }

    private BooleanBuilder buildSearchBuilder(String kwType, String kw) {
        BooleanBuilder builder = new BooleanBuilder();

        if (kw == null || kw.isBlank()) {
            return builder;
        }

        switch (kwType) {
            case "username" -> builder.and(member.username.contains(kw));
            case "nickname" -> builder.and(member.nickname.contains(kw));
            default -> builder.and(member.username.contains(kw).or(member.nickname.contains(kw)));
        }

        return builder;
    }
}
