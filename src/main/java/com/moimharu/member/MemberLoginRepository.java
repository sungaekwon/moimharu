package com.moimharu.member;

import java.util.List;
import java.util.Optional;

import com.moimharu.member.entity.LoginProvider;
import com.moimharu.member.entity.MemberLogin;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.25권성애 — member_login 읽기 · 쓰기
public interface MemberLoginRepository extends JpaRepository<MemberLogin, Long> {

    // 로그인한 곳 + 그곳 회원 번호로 찾기 (없으면 처음 온 사람 → 가입)
    Optional<MemberLogin> findByProviderAndProviderId(LoginProvider provider, String providerId);

    // [추가]2026.12.27권성애 14번 내 정보 — 내 로그인 방법 모두 (연결한 순서)
    List<MemberLogin> findAllByMemberIdOrderByCreatedAt(Long memberId);
}
