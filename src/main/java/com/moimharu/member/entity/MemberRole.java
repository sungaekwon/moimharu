package com.moimharu.member.entity;

// [추가]2026.12.29권성애 20번 — 회원 역할 (member.role 칸에 글자 그대로 저장)
//   USER  : 일반 회원 (가입하면 모두)
//   ADMIN : 운영자 — 운영 탭 · /api/admin/** · 새 의견 알림 (DB 에서 UPDATE 로만 지정)
public enum MemberRole {
    USER,
    ADMIN
}
