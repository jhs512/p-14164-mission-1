package com.back.domain.wiseSaying.wiseSaying.repository;

import com.back.domain.wiseSaying.wiseSaying.entity.QWiseSaying;
import com.back.domain.wiseSaying.wiseSaying.entity.WiseSaying;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RequiredArgsConstructor
public class WiseSayingRepositoryImpl implements WiseSayingRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Optional<WiseSaying> findQById(int id) {
        QWiseSaying wiseSaying = QWiseSaying.wiseSaying;
        return Optional.ofNullable(queryFactory
                .selectFrom(wiseSaying)
                .where(wiseSaying.id.eq(id))
                .fetchOne());
    }

    @Override
    public List<WiseSaying> findQAll() {
        return queryFactory.selectFrom(QWiseSaying.wiseSaying).orderBy(QWiseSaying.wiseSaying.id.desc()).fetch();
    }

    @Override
    public long qCount() {
        return  Objects.requireNonNullElse(
                queryFactory.select(QWiseSaying.wiseSaying.count()).from(QWiseSaying.wiseSaying).fetchOne(),
                0L
        );
    }
}
