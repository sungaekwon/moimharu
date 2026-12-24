package com.moimharu.member;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

// [추가]2026.12.24권성애 — 세션에 들어가는 "로그인한 사람" 정보
//   컨트롤러에서 @AuthenticationPrincipal MemberPrincipal principal 로 꺼내 씀
//   Serializable : 나중에 세션을 MySQL 에 저장할 때(spring-session-jdbc) 그대로 쓰려고
//   ★ 꼭 필요한 값(회원 번호 · 닉네임)만 담음 — 카카오 원본 정보는 세션에 넣지 않음
@Getter
@RequiredArgsConstructor
public class MemberPrincipal implements OAuth2User, Serializable {

    private final Long memberId;
    private final String nickname;

    // OAuth2User 규칙: 사용자 정보 묶음
    @Override
    public Map<String, Object> getAttributes() {
        return Map.of("memberId", memberId, "nickname", nickname);
    }

    // OAuth2User 규칙: 권한 — 지금은 모두 일반 회원
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    // OAuth2User 규칙: 이 사람을 가리키는 이름 = 회원 번호
    @Override
    public String getName() {
        return String.valueOf(memberId);
    }
}
