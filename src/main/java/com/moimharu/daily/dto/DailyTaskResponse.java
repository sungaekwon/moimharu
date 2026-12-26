package com.moimharu.daily.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.moimharu.daily.entity.TimeSlot;

// [추가]2026.12.26권성애 — 할 일 한 줄 (03 홈 목록)
public record DailyTaskResponse(
        Long taskId,
        LocalDate taskDate,
        String title,
        TimeSlot timeSlot,
        // 연결한 모임 (없으면 둘 다 null) → 화면 배지 "모임 · 아침산책"
        Long clubId,
        String clubName,
        boolean done,
        LocalDateTime doneAt) {
}
