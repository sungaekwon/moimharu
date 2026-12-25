package com.moimharu.member.entity;

// [추가]2026.12.25권성애 — 로그인한 곳 (member_login.provider)
//   소문자 이름(kakao · google · naver)은 스프링 시큐리티 등록 이름(registrationId)과 같음
public enum LoginProvider {
    KAKAO,
    GOOGLE,
    NAVER
}
