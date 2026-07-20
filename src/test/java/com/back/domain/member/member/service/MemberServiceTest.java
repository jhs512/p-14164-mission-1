package com.back.domain.member.member.service;

import com.back.domain.member.member.entity.Member;
import com.back.global.jpa.JpaConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({JpaConfig.class, MemberService.class})
@ActiveProfiles("test")
class MemberServiceTest {
    @Autowired
    private MemberService memberService;

    @Test
    void count_저장한_회원수를_반환한다() {
        memberService.join("user1", "1234", "닉네임1");
        memberService.join("user2", "1234", "닉네임2");

        assertThat(memberService.count()).isEqualTo(2);
    }

    @Test
    void findByUsername_존재하는_회원을_조회한다() {
        memberService.join("user1", "1234", "닉네임1");

        Optional<Member> found = memberService.findByUsername("user1");

        assertThat(found).isPresent();
        assertThat(found.get().getNickname()).isEqualTo("닉네임1");
    }

    @Test
    void findByUsername_존재하지_않으면_빈값을_반환한다() {
        Optional<Member> found = memberService.findByUsername("no-such-user");

        assertThat(found).isEmpty();
    }
}