package com.moimharu.daily.entity;

// [추가]2026.12.27권성애 — 오늘 기분 5단계 (DB 에는 이름 그대로 저장: mood = 'GOOD')
//   화면 글자는 clubLabel.js 의 MOODS 에서 짝지음 (최고 · 좋음 · 보통 · 별로 · 지침)
public enum Mood {
    GREAT,
    GOOD,
    SOSO,
    BAD,
    TIRED
}
