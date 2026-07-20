package com.back.domain.member.member.repository;


import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.entity.QMember;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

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
}
