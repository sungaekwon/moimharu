package com.moimharu.member;

import com.moimharu.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.24권성애 — member 테이블 조회
// [추가]2026.12.25권성애 findByKakaoId 삭제 → 로그인 방법으로 찾기는 MemberLoginRepository.findByProviderAndProviderId
public interface MemberRepository extends JpaRepository<Member, Long> {
}
