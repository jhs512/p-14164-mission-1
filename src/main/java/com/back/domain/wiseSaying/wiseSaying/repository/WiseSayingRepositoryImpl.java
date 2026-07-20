package com.back.domain.wiseSaying.wiseSaying.repository;

import com.back.domain.wiseSaying.wiseSaying.entity.QWiseSaying;
import com.back.domain.wiseSaying.wiseSaying.entity.WiseSaying;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class WiseSayingRepositoryImpl implements WiseSayingRepositoryCustom{

	private final JPAQueryFactory jpaQueryFactory;
	static final QWiseSaying wiseSaying = QWiseSaying.wiseSaying;

	@Override
	public Optional<WiseSaying> findQById(int id) {

		return Optional.ofNullable(
				jpaQueryFactory
						.selectFrom(wiseSaying)
						.where(
								wiseSaying.id.eq(id)
						).fetchOne()
		);
	}

	@Override
	public List<WiseSaying> findQAll() {

		return jpaQueryFactory
				.selectFrom(wiseSaying)
				.fetch();
	}

	@Override
	public Long qCount() {

		return jpaQueryFactory
				.select(wiseSaying.count())
				.from(wiseSaying).fetchOne();
	}
}
