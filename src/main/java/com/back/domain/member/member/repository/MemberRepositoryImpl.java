package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.entity.QMember;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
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

	@Override
	public Page<Member> findQPaged(String kwType, String kw, Pageable pageable) {
		List<Member> content = jpaQueryFactory
				.selectFrom(member)
				.where(
						keyWordSearch(kwType, kw)
				)
				.offset(pageable.getOffset())
				.limit(pageable.getPageSize())
				.fetch();

		long total = jpaQueryFactory
				.select(member.count())
				.from(member)
				.where(keyWordSearch(kwType, kw))
				.fetchOne();

		return new PageImpl<>(content, pageable, total);
	}

	private BooleanExpression keyWordSearch(String kwType, String kw) {
		return switch (kwType) {
			case "username" -> member.username.containsIgnoreCase(kw);
			case "nickname" -> member.nickname.containsIgnoreCase(kw);
			default -> null;
		};
	}

}

