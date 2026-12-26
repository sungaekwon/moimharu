package com.moimharu.club.dto;

import jakarta.validation.constraints.NotNull;

// [추가]2026.12.26권성애 — PATCH /api/club/{clubId}/alarm 요청 (이 모임 알림 켜기 · 끄기)
//   예) {"alarmOn": false}
public record ClubAlarmRequest(
        @NotNull Boolean alarmOn) {
}
