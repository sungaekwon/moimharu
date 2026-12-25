package com.moimharu.club.entity;

// [추가]2026.12.25권성애 — 모임 종류 6가지 (04 목록 칩 · 05 만들기 선택)
//   DB 에는 글자 그대로 저장 (WORKOUT 등), 화면 이름(운동 등)은 리액트가 붙임
public enum ClubType {
    // 운동 · 산책
    WORKOUT,
    // 스터디
    STUDY,
    // 취미
    HOBBY,
    // 식사
    MEAL,
    // 봉사
    VOLUNTEER,
    // 기타
    ETC
}
