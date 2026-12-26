package com.moimharu.schedule.event;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// [추가]2026.12.26권성애 — "일정이 지워졌다" 이벤트 (ClubScheduleService.deleteSchedule 이 던짐)
//   커밋 뒤에는 일정 · 참석 줄이 이미 없음 → 알림에 필요한 값을 지우기 전에 모두 담아 둠
//   받는 곳: NotificationEventListener.onScheduleCanceled
public record ScheduleCanceledEvent(
        Long scheduleId,
        Long clubId,
        LocalDate scheduleDate,
        LocalTime startTime,
        String place,
        // 지운 사람 (알림에서 뺌)
        Long deleterId,
        // 지우기 전 참석자 번호
        List<Long> attendeeIds) {
}
