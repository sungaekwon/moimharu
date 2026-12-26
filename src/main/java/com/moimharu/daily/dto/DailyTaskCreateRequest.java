package com.moimharu.daily.dto;

import java.time.LocalDate;

import com.moimharu.daily.entity.TimeSlot;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// [추가]2026.12.26권성애 — POST /api/daily-task 요청 (09 할 일 추가)
//   예) {"taskDate":"2026-12-27","title":"운동하기","timeSlot":"MORNING","clubId":2}  (clubId 는 빼거나 null = 연결 안 함)
public record DailyTaskCreateRequest(
        @NotNull LocalDate taskDate,
        @NotBlank @Size(max = 50) String title,
        @NotNull TimeSlot timeSlot,
        Long clubId) {
}
