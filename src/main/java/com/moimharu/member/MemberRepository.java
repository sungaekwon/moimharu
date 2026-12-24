package com.moimharu.member;

import java.util.Optional;

import com.moimharu.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.24권성애 — member 테이블 조회
public interface MemberRepository extends JpaRepository<Member, Long> {

    // 카카오 회원 번호로 회원 1명 찾기 (없으면 Optional.empty)
    Optional<Member> findByKakaoId(Long kakaoId);
}
