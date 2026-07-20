package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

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

        assertThat(count).isEqualTo(5);
    }

    @Test
    @DisplayName("findQByUsername")
    void t2() {
        Member member = memberRepository.findQByUsername("user1").get();

        assertThat(member.getNickname()).isEqualTo("유저1");
    }

    @Test
    @DisplayName("findQPaged: all 검색어로 '1' 검색 -> 결과 1개")
    void t3() {
        Page<Member> page = memberRepository.findQPaged("all", "1", PageRequest.of(0, 10, Sort.by("id").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("findQPaged: username 검색어로 '유저' 검색 -> 결과 0개")
    void t4() {
        Page<Member> page = memberRepository.findQPaged("username", "유저", PageRequest.of(0, 10, Sort.by("username").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(0);
    }

    @Test
    @DisplayName("findQPaged: nickname 검색어로 '유저' 검색 -> 결과 3개")
    void t5() {
        Page<Member> page = memberRepository.findQPaged("nickname", "유저", PageRequest.of(0, 10, Sort.by("nickname").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    @Test
    @DisplayName("findQPaged: username 검색어로 'user' 검색 -> 결과 3개")
    void t6() {
        Page<Member> page = memberRepository.findQPaged("username", "user", PageRequest.of(0, 10, Sort.by("username").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    @Test
    @DisplayName("findQPaged: nickname 검색어로 'user' 검색 -> 결과 0개")
    void t7() {
        Page<Member> page = memberRepository.findQPaged("nickname", "user", PageRequest.of(0, 10, Sort.by("nickname").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(0);
    }

    @Test
    @DisplayName("findQPaged: username 검색어로 'user' 검색 및 pageSize 2 적용 -> 결과 2개")
    void t8() {
        Page<Member> page = memberRepository.findQPaged("username", "user", PageRequest.of(0, 2, Sort.by("username").ascending()));

        assertThat(page.getContent().size()).isEqualTo(2);
        assertThat(page.getTotalElements()).isEqualTo(3);
    }
}
