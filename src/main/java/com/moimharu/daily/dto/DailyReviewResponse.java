package com.moimharu.daily.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.moimharu.daily.entity.Mood;

// [추가]2026.12.27권성애 — GET /api/daily-review?date= 응답 (돌아보기 화면을 한 번에)
public record DailyReviewResponse(
        LocalDate reviewDate,
        // 아직 안 썼으면 false (mood · memo · updatedAt 은 null)
        boolean written,
        Mood mood,
        String memo,
        LocalDateTime updatedAt,
        // 쓰거나 고칠 수 있는 날인지 (오늘 · 어제만 true)
        boolean editable,
        // 화면 위 "할 일 2 / 3 완료"
        int doneCount,
        int totalCount) {
}
