package com.back.domain.member.member.repository;

import com.back.domain.member.member.entity.Member;
import com.back.global.jpa.JpaConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaConfig.class)
@ActiveProfiles("test")
class MemberRepositoryTest {
    @Autowired
    private MemberRepository memberRepository;

    @Test
    void findQByUsername_존재하는_유저를_조회한다() {
        memberRepository.save(new Member("user1", "1234", "닉네임1"));

        Optional<Member> found = memberRepository.findQByUsername("user1");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("user1");
    }

    @Test
    void findQByUsername_존재하지_않으면_빈값을_반환한다() {
        Optional<Member> found = memberRepository.findQByUsername("no-such-user");

        assertThat(found).isEmpty();
    }

    @Test
    void qCount_저장한_회원수를_반환한다() {
        memberRepository.save(new Member("user1", "1234", "닉네임1"));
        memberRepository.save(new Member("user2", "1234", "닉네임2"));

        assertThat(memberRepository.qCount()).isEqualTo(2);
    }

    @Test
    void findQPaged_username에_키워드가_포함된_회원만_조회된다() {
        memberRepository.save(new Member("user1", "1234", "닉네임1"));
        memberRepository.save(new Member("user2", "1234", "닉네임2"));
        memberRepository.save(new Member("other", "1234", "닉네임3"));

        Page<Member> found = memberRepository.findQPaged("username", "user", PageRequest.of(0, 10));

        assertThat(found.getContent()).hasSize(2);
        assertThat(found.getContent())
                .extracting(Member::getUsername)
                .containsExactlyInAnyOrder("user1", "user2");
    }

    @Test
    void findQPaged_페이지_크기만큼_잘라서_조회된다() {
        memberRepository.save(new Member("user1", "1234", "닉네임1"));
        memberRepository.save(new Member("user2", "1234", "닉네임2"));
        memberRepository.save(new Member("user3", "1234", "닉네임3"));

        Page<Member> found = memberRepository.findQPaged("username", "user", PageRequest.of(0, 2));

        assertThat(found.getContent()).hasSize(2);
        assertThat(found.getTotalElements()).isEqualTo(3);
        assertThat(found.getTotalPages()).isEqualTo(2);
    }

    @Test
    void findQPaged_nickname에_키워드가_포함된_회원만_조회된다() {
        memberRepository.save(new Member("user1", "1234", "닉네임1"));
        memberRepository.save(new Member("user2", "1234", "닉네임2"));
        memberRepository.save(new Member("user3", "1234", "no-match"));

        Page<Member> found = memberRepository.findQPaged("nickname", "닉네임", PageRequest.of(0, 10));

        assertThat(found.getContent()).hasSize(2);
        assertThat(found.getContent())
                .extracting(Member::getUsername)
                .containsExactlyInAnyOrder("user1", "user2");
    }

    @Test
    void findQPaged_일치하는_결과가_없으면_빈_페이지를_반환한다() {
        memberRepository.save(new Member("user1", "1234", "닉네임1"));

        Page<Member> found = memberRepository.findQPaged("username", "no-such-keyword", PageRequest.of(0, 10));

        assertThat(found.getContent()).isEmpty();
        assertThat(found.getTotalElements()).isEqualTo(0);
    }

    @Test
    void findQPaged_알수없는_kwType이면_username_nickname_모두에서_검색된다() {
        memberRepository.save(new Member("keyword1", "1234", "닉네임1"));
        memberRepository.save(new Member("user2", "1234", "keyword2"));
        memberRepository.save(new Member("other", "1234", "no-match"));

        Page<Member> found = memberRepository.findQPaged("unknown", "keyword", PageRequest.of(0, 10));

        assertThat(found.getContent()).hasSize(2);
        assertThat(found.getContent())
                .extracting(Member::getUsername)
                .containsExactlyInAnyOrder("keyword1", "user2");
    }

    @Test
    void findQPaged_정렬을_지정하지_않으면_id_내림차순으로_조회된다() {
        Member m1 = memberRepository.save(new Member("user1", "1234", "닉네임1"));
        Member m2 = memberRepository.save(new Member("user2", "1234", "닉네임2"));
        Member m3 = memberRepository.save(new Member("user3", "1234", "닉네임3"));

        Page<Member> found = memberRepository.findQPaged("username", "user", PageRequest.of(0, 10));

        assertThat(found.getContent())
                .extracting(Member::getId)
                .containsExactly(m3.getId(), m2.getId(), m1.getId());
    }

    @Test
    void findQPaged_username_오름차순으로_정렬된다() {
        memberRepository.save(new Member("user3", "1234", "닉네임1"));
        memberRepository.save(new Member("user1", "1234", "닉네임2"));
        memberRepository.save(new Member("user2", "1234", "닉네임3"));

        Page<Member> found = memberRepository.findQPaged(
                "username", "user", PageRequest.of(0, 10, Sort.by(Sort.Order.asc("username")))
        );

        assertThat(found.getContent())
                .extracting(Member::getUsername)
                .containsExactly("user1", "user2", "user3");
    }

    @Test
    void findQPaged_username_내림차순으로_정렬된다() {
        memberRepository.save(new Member("user3", "1234", "닉네임1"));
        memberRepository.save(new Member("user1", "1234", "닉네임2"));
        memberRepository.save(new Member("user2", "1234", "닉네임3"));

        Page<Member> found = memberRepository.findQPaged(
                "username", "user", PageRequest.of(0, 10, Sort.by(Sort.Order.desc("username")))
        );

        assertThat(found.getContent())
                .extracting(Member::getUsername)
                .containsExactly("user3", "user2", "user1");
    }

    @Test
    void findQPaged_nickname_오름차순으로_정렬된다() {
        memberRepository.save(new Member("user1", "1234", "다"));
        memberRepository.save(new Member("user2", "1234", "가"));
        memberRepository.save(new Member("user3", "1234", "나"));

        Page<Member> found = memberRepository.findQPaged(
                "username", "user", PageRequest.of(0, 10, Sort.by(Sort.Order.asc("nickname")))
        );

        assertThat(found.getContent())
                .extracting(Member::getNickname)
                .containsExactly("가", "나", "다");
    }

    @Test
    void findQPaged_nickname_내림차순으로_정렬된다() {
        memberRepository.save(new Member("user1", "1234", "다"));
        memberRepository.save(new Member("user2", "1234", "가"));
        memberRepository.save(new Member("user3", "1234", "나"));

        Page<Member> found = memberRepository.findQPaged(
                "username", "user", PageRequest.of(0, 10, Sort.by(Sort.Order.desc("nickname")))
        );

        assertThat(found.getContent())
                .extracting(Member::getNickname)
                .containsExactly("다", "나", "가");
    }

    @Test
    void findQPaged_알수없는_정렬속성이면_id_내림차순으로_정렬된다() {
        Member m1 = memberRepository.save(new Member("user1", "1234", "닉네임1"));
        Member m2 = memberRepository.save(new Member("user2", "1234", "닉네임2"));
        Member m3 = memberRepository.save(new Member("user3", "1234", "닉네임3"));

        Page<Member> found = memberRepository.findQPaged(
                "username", "user", PageRequest.of(0, 10, Sort.by(Sort.Order.asc("password")))
        );

        assertThat(found.getContent())
                .extracting(Member::getId)
                .containsExactly(m3.getId(), m2.getId(), m1.getId());
    }

    @Test
    void findQPaged_kwType과_kw_조합별로_예상한_건수가_조회된다() {
        memberRepository.save(new Member("user1", "1234", "유저1"));
        memberRepository.save(new Member("user2", "1234", "유저2"));
        memberRepository.save(new Member("user3", "1234", "유저3"));

        assertThat(memberRepository.findQPaged("all", "1", PageRequest.of(0, 10, Sort.by("id").ascending()))
                .getContent()).hasSize(1);

        assertThat(memberRepository.findQPaged("username", "유저", PageRequest.of(0, 10, Sort.by("username").ascending()))
                .getContent()).hasSize(0);

        assertThat(memberRepository.findQPaged("nickname", "유저", PageRequest.of(0, 10, Sort.by("nickname").ascending()))
                .getContent()).hasSize(3);

        assertThat(memberRepository.findQPaged("username", "user", PageRequest.of(0, 10, Sort.by("username").ascending()))
                .getContent()).hasSize(3);

        assertThat(memberRepository.findQPaged("nickname", "user", PageRequest.of(0, 10, Sort.by("nickname").ascending()))
                .getContent()).hasSize(0);

        assertThat(memberRepository.findQPaged("username", "user", PageRequest.of(0, 2, Sort.by("username").ascending()))
                .getContent()).hasSize(2);
    }
}
