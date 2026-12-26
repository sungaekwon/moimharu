package com.moimharu.push.entity;

// [추가]2026.12.26권성애 — 알림 종류 (notification_log.notification_type)
public enum NotificationType {
    // 새 일정 — 만든 사람을 뺀 모임 멤버에게
    NEW_SCHEDULE,
    // 참석 — 참석한 본인을 뺀 모임 멤버에게 (같은 사람 · 같은 일정은 한 번만)
    ATTEND,
    // 일정 취소 — 그 일정에 참석한 사람에게 (지운 사람 빼고)
    SCHEDULE_CANCEL
    // 14번 오후 10시 알림 때 DAILY_REVIEW 추가
}
