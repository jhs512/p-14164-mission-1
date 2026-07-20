package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import java.util.Optional;

import com.back.domain.member.member.entity.QMember;


@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public long qCount() {
        QMember member = QMember.member;
        
        Long count = queryFactory
                .select(member.count())
                .from(member)
                .fetchOne();
                
        return count != null ? count : 0L;
    }

    @Override
    public Optional<Member> findQByUsername(String username) {
        QMember member = QMember.member;
        
        return Optional.ofNullable(
                queryFactory
                        .select(member)
                        .from(member)
                        .where(member.username.eq(username))
                        .fetchOne()
        );
    }
}
