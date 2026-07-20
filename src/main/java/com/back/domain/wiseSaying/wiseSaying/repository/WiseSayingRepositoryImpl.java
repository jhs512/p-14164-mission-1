package com.back.domain.wiseSaying.wiseSaying.repository;

import com.back.domain.wiseSaying.wiseSaying.entity.WiseSaying;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Optional;

import com.back.domain.wiseSaying.wiseSaying.entity.QWiseSaying;

@RequiredArgsConstructor
public class WiseSayingRepositoryImpl implements WiseSayingRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public long qCount() {
        QWiseSaying wiseSaying = QWiseSaying.wiseSaying;
        
        Long count = queryFactory
                .select(wiseSaying.count())
                .from(wiseSaying)
                .fetchOne();
                
        return count != null ? count : 0L;
    }

    @Override
    public Optional<WiseSaying> findQById(int id) {
        QWiseSaying wiseSaying = QWiseSaying.wiseSaying;
        
        return Optional.ofNullable(
                queryFactory
                        .select(wiseSaying)
                        .from(wiseSaying)
                        .where(wiseSaying.id.eq(id))
                        .fetchOne()
        );
    }

    @Override
    public List<WiseSaying> findQAll() {
        QWiseSaying wiseSaying = QWiseSaying.wiseSaying;
        
        return queryFactory
                .select(wiseSaying)
                .from(wiseSaying)
                .fetch();
    }
}
