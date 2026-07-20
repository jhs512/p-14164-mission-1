package com.back.domain.member.member.repository;


import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.entity.QMember;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Repository
public class MemberRepositoryImpl implements MemberRepositoryCustom {

    private final JPAQueryFactory jpaQueryFactory;

    public long qCount() {
        QMember member = QMember.member;

        Long count = jpaQueryFactory
                .select(member.count())
                .from(member)
                .fetchOne();

        return count == null ? 0 : count;
    }

    public Optional<Member> findQByUsername(String username) {
        QMember member = QMember.member;

        Member result =  jpaQueryFactory
                .selectFrom(member)
                .where(member.username.eq(username))
                .fetchOne();

        return Optional.ofNullable(result);
    }

    @Override
    public Page<Member> findQPaged(String kwType, String kw, Pageable pageable) {

        QMember member = QMember.member;

        JPAQuery<Member> query = jpaQueryFactory
                .selectFrom(member);
        JPAQuery<Long> totalQuery = jpaQueryFactory
                .select(member.count())
                .from(member);

        if (kwType.equals("username")) {
            query
                    .where(member.username.contains(kw));
            totalQuery
                    .where(member.username.contains(kw));
        }
        else if (kwType.equals("nickname")) {
            query
                    .where(member.nickname.contains(kw));
            totalQuery
                    .where(member.nickname.contains(kw));
        }
        else {
            query
                    .where(member.username.contains(kw).or(member.nickname.contains(kw)));
            totalQuery
                    .where(member.username.contains(kw).or(member.nickname.contains(kw)));
        }

        for (var order : pageable.getSort()) {
            switch(order.getProperty()) {
                case "id":
                    query.orderBy( order.isAscending() ? member.id.asc() : member.id.desc());
                    break;
                case "username":
                    query.orderBy( order.isAscending() ? member.username.asc() : member.username.desc());
                    break;
                case "nickname":
                    query.orderBy( order.isAscending() ? member.nickname.asc() : member.nickname.desc());
                    break;
            }

        }

        List<Member> results = query
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        return PageableExecutionUtils.getPage(results, pageable, () -> {
            Long ret = totalQuery.fetchFirst();

            return ret == null ? 0L : ret;
        });
    }
}
