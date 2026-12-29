package com.moimharu.push.entity;

// [추가]2026.12.26권성애 — 알림 종류 (notification_log.notification_type)
public enum NotificationType {
    // 새 일정 — 만든 사람을 뺀 모임 멤버에게
    NEW_SCHEDULE,
    // 참석 — 참석한 본인을 뺀 모임 멤버에게 (같은 사람 · 같은 일정은 한 번만)
    ATTEND,
    // 일정 취소 — 그 일정에 참석한 사람에게 (지운 사람 빼고)
    SCHEDULE_CANCEL,
    // [추가]2026.12.27권성애 14번 돌아보기 알림 — 그날 돌아보기를 안 쓴 사람에게 하루 한 번 (target_key = 날짜 "2026-12-27")
    REVIEW_REMINDER,
    // [추가]2026.12.28권성애 19번 모임 나감 — 모임장에게 (target_key = "모임:나간 사람:날짜" → 같은 사람 · 같은 모임은 하루 한 번)
    CLUB_LEAVE,
    // [추가]2026.12.29권성애 20번 새 의견 — 운영자(ADMIN)에게 (target_key = 의견 번호 → 한 번만)
    FEEDBACK_NEW
}
