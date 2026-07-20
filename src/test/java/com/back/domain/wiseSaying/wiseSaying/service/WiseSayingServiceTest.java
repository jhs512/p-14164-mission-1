package com.back.domain.wiseSaying.wiseSaying.service;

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
@Import({JpaConfig.class, WiseSayingService.class})
@ActiveProfiles("test")
class WiseSayingServiceTest {
    @Autowired
    private WiseSayingService wiseSayingService;

    @Test
    void findById_저장한_명언을_조회한다() {
        WiseSaying wiseSaying = wiseSayingService.write("내용1", "작가1");

        Optional<WiseSaying> found = wiseSayingService.findById(wiseSaying.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getContent()).isEqualTo("내용1");
    }

    @Test
    void findById_존재하지_않으면_빈값을_반환한다() {
        Optional<WiseSaying> found = wiseSayingService.findById(9999);

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_저장한_개수만큼_조회된다() {
        wiseSayingService.write("내용1", "작가1");
        wiseSayingService.write("내용2", "작가2");

        List<WiseSaying> all = wiseSayingService.findAll();

        assertThat(all).hasSize(2);
    }

    @Test
    void count_저장한_개수를_반환한다() {
        wiseSayingService.write("내용1", "작가1");
        wiseSayingService.write("내용2", "작가2");

        assertThat(wiseSayingService.count()).isEqualTo(2);
    }
}