package com.moimharu.schedule.event;

// [추가]2026.12.26권성애 — "누가 참석했다" 이벤트 (AttendanceService.attend 가 던짐)
//   받는 곳: NotificationEventListener.onAttendanceCreated
public record AttendanceCreatedEvent(Long scheduleId, Long attendeeId) {
}
