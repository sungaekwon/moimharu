package com.moimharu.schedule.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// [추가]2026.12.25권성애 — POST /api/club/{clubId}/schedule 요청 (08 일정 만들기)
//   예) {"scheduleDate":"2026-12-28","startTime":"07:00","place":"정문 앞","memo":"비 오면 취소해요"}
public record ScheduleCreateRequest(
        @NotNull LocalDate scheduleDate,
        @NotNull LocalTime startTime,
        @NotBlank @Size(max = 50) String place,
        // 빈칸 가능
        @Size(max = 100) String memo) {
}
