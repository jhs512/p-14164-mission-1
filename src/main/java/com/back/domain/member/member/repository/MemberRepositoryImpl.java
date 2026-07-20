package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.QMember;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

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
}
