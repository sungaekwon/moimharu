package com.moimharu.member.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// [추가]2026.12.25권성애 — member_login 테이블 (로그인 방법 하나당 한 줄)
//   회원 1명 : 로그인 방법 여러 개 (지금은 1개씩, 나중에 12 내 정보에서 "구글도 연결"하면 같은 회원에 한 줄 더)
//   예) member_id 1 → (KAKAO, 5289514091), (GOOGLE, 1048…)
@Entity
@Table(name = "member_login",
        // 같은 곳의 같은 계정은 한 줄만 (같은 카카오 계정으로 회원 두 명 금지)
        uniqueConstraints = @UniqueConstraint(name = "uk_member_login_provider", columnNames = {"provider", "provider_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberLogin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_login_id")
    private Long memberLoginId;

    // 어느 회원의 로그인 방법인지 (member.member_id, 탈퇴하면 같이 삭제 — DB 외래키)
    @Column(name = "member_id", nullable = false)
    private Long memberId;

    // KAKAO · GOOGLE · NAVER
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "provider", nullable = false, length = 10)
    private LoginProvider provider;

    // 그곳에서 주는 회원 번호 — 카카오 숫자, 구글 긴 숫자 글자, 네이버 영문 섞인 글자 → 모두 글자로 저장
    @Column(name = "provider_id", nullable = false, length = 100)
    private String providerId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static MemberLogin create(Long memberId, LoginProvider provider, String providerId) {
        MemberLogin memberLogin = new MemberLogin();
        memberLogin.memberId = memberId;
        memberLogin.provider = provider;
        memberLogin.providerId = providerId;
        memberLogin.createdAt = LocalDateTime.now();
        return memberLogin;
    }
}
