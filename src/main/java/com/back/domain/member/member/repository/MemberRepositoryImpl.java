package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.entity.QMember;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepositoryCustom{

	private final JPAQueryFactory jpaQueryFactory;
	static final QMember member = QMember.member;

	@Override
	public long qCount() {

		return jpaQueryFactory
				.select(member.count())
				.from(member).fetchOne();
	}

	@Override
	public Optional<Member> findQByUsername(String username) {

		return Optional.ofNullable(
				jpaQueryFactory
						.selectFrom(member)
						.where(
								member.username.containsIgnoreCase(username)
						).fetchOne()
		);
	}
}

