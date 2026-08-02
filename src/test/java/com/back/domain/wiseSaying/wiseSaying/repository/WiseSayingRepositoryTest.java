package com.back.domain.wiseSaying.wiseSaying.repository;

import com.back.domain.wiseSaying.wiseSaying.entity.WiseSaying;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
public class WiseSayingRepositoryTest {

    @Autowired
    private WiseSayingRepository wiseSayingRepository;

    @Test
    @DisplayName("qCount")
    void t1() {
        long count = wiseSayingRepository.qCount();

        assertThat(count).isEqualTo(5);
    }

    @Test
    @DisplayName("findQById")
    void t2() {
        WiseSaying wiseSaying = wiseSayingRepository.findQById(1).get();

        assertThat(wiseSaying.getContent()).isEqualTo("명언 1");
    }

    @Test
    @DisplayName("findQAll")
    void t3() {
        List<WiseSaying> wiseSayings = wiseSayingRepository.findQAll();

        assertThat(wiseSayings.size()).isEqualTo(5);
    }
}
