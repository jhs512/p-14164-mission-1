package com.back.wiseSaying.wiseSaying.repository;

import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.repository.MemberRepository;
import com.back.domain.wiseSaying.wiseSaying.entity.WiseSaying;
import com.back.domain.wiseSaying.wiseSaying.repository.WiseSayingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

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

        assertThat(count).isEqualTo(wiseSayingRepository.count());
    }

    @Test
    @DisplayName("qById")
    void t2() {
        int id = 1;
        WiseSaying count = wiseSayingRepository.findQById(id).get();

        assertThat(count).isEqualTo(wiseSayingRepository.findQById(id).get());
    }

    @Test
    @DisplayName("qAll")
    void t3() {
        List<WiseSaying> list1 = wiseSayingRepository.findQAll();
        List<WiseSaying> list2 = wiseSayingRepository.findQAll();

        assertThat(list1.size()).isEqualTo(list2.size());

        for (int i = 0; i < list1.size(); i++) {
            assertThat(list1.get(i)).isEqualTo(list2.get(i));
        }
    }

}
