package com.moimharu.daily.dto;

import jakarta.validation.constraints.NotNull;

// [추가]2026.12.26권성애 — PATCH /api/daily-task/{taskId}/done 요청   예) {"done": true}
public record DailyTaskDoneRequest(
        @NotNull Boolean done) {
}
