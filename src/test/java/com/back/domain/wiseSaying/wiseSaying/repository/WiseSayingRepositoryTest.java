package com.back.domain.wiseSaying.wiseSaying.repository;

import com.back.domain.wiseSaying.wiseSaying.entity.WiseSaying;
import com.back.global.jpa.JpaConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaConfig.class)
@ActiveProfiles("test")
class WiseSayingRepositoryTest {
    @Autowired
    private WiseSayingRepository wiseSayingRepository;

    @Test
    void findQById_존재하는_명언을_조회한다() {
        WiseSaying wiseSaying = wiseSayingRepository.save(new WiseSaying("내용1", "작가1"));

        Optional<WiseSaying> found = wiseSayingRepository.findQById(wiseSaying.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getContent()).isEqualTo("내용1");
    }

    @Test
    void findQById_존재하지_않으면_빈값을_반환한다() {
        Optional<WiseSaying> found = wiseSayingRepository.findQById(9999);

        assertThat(found).isEmpty();
    }

    @Test
    void findQAll_저장한_개수만큼_조회된다() {
        wiseSayingRepository.save(new WiseSaying("내용1", "작가1"));
        wiseSayingRepository.save(new WiseSaying("내용2", "작가2"));

        List<WiseSaying> all = wiseSayingRepository.findQAll();

        assertThat(all).hasSize(2);
    }

    @Test
    void qCount_저장한_명언수를_반환한다() {
        wiseSayingRepository.save(new WiseSaying("내용1", "작가1"));
        wiseSayingRepository.save(new WiseSaying("내용2", "작가2"));

        assertThat(wiseSayingRepository.qCount()).isEqualTo(2);
    }
}
