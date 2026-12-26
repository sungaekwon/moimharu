package com.moimharu.schedule.event;

// [추가]2026.12.26권성애 — "일정이 만들어졌다" 이벤트 (ClubScheduleService.createSchedule 이 던짐)
//   받는 곳: NotificationEventListener.onScheduleCreated (파라미터 타입으로 연결)
public record ScheduleCreatedEvent(Long scheduleId, Long creatorId) {
}
