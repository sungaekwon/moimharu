package com.moimharu.push.entity;

// [추가]2026.12.26권성애 — 알림 상태 (notification_log.status)
public enum NotificationStatus {
    // 보내기 전 (기록만 해 둔 상태, 14번은 조건부 UPDATE 로 READY → SENT)
    READY,
    // 기기 한 대 이상에 접수 성공
    SENT,
    // 기기가 없거나 모두 실패
    FAILED
}
