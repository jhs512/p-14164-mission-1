package com.back.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.back.domain.member.member.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
public class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("qCount")
    void t1() {
        long count = memberRepository.qCount();

        assertThat(count).isEqualTo(memberRepository.count());
    }

    @Test
    @DisplayName("qByUsername")
    void t2() {
        String username = "user1";
        Member count = memberRepository.findQByUsername(username).get();

        assertThat(count).isEqualTo(memberRepository.findByUsername(username).get());
    }

    @Test
    @DisplayName("qPaged 1")
    void t3() {
        Page<Member> ret = memberRepository.findQPaged("username", "유저",
                PageRequest.of(0, 10, Sort.by("username").ascending()));

        assertThat(ret.getNumberOfElements()).isEqualTo(0);
    }

    @Test
    @DisplayName("qPaged 2")
    void t4() {
        Page<Member> ret = memberRepository.findQPaged("nickname", "유저",
                PageRequest.of(0, 10, Sort.by("nickname").ascending()));

        assertThat(ret.getNumberOfElements()).isEqualTo(3);
    }

    @Test
    @DisplayName("qPaged 3")
    void t5() {
        Page<Member> ret = memberRepository.findQPaged("username", "user",
                PageRequest.of(0, 10, Sort.by("username").ascending()));

        assertThat(ret.getNumberOfElements()).isEqualTo(3);
    }

    @Test
    @DisplayName("qPaged 4")
    void t6() {
        Page<Member> ret = memberRepository.findQPaged("nickname", "user",
                PageRequest.of(0, 10, Sort.by("username").ascending()));

        assertThat(ret.getNumberOfElements()).isEqualTo(0);
    }

    @Test
    @DisplayName("qPaged 5")
    void t7() {
        Page<Member> ret = memberRepository.findQPaged("username", "user",
                PageRequest.of(0, 2, Sort.by("username").ascending()));

        assertThat(ret.getNumberOfElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("qPaged 6")
    void t8() {
        Page<Member> ret = memberRepository.findQPaged("all", "1",
                PageRequest.of(0, 10, Sort.by("username").ascending()));

        assertThat(ret.getNumberOfElements()).isEqualTo(1);
    }

}
