package com.moimharu.feedback.entity;

// [추가]2026.12.29권성애 20번 — 처리 상태 (운영자가 바꿈, 20-②)
public enum FeedbackStatus {
    // 접수 (방금 옴)
    RECEIVED,
    // 확인 (운영자가 읽음)
    CHECKED,
    // 반영 (고침 · 넣음)
    DONE,
    // 안 함 (이유는 admin_reply 에)
    REJECTED
}
